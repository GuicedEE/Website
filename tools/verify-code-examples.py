"""Exercise the Code examples browser, GitHub Raw sources and responsive aside."""
from pathlib import Path
import os
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile
import xml.etree.ElementTree as ET
import argparse
import json
from playwright.sync_api import sync_playwright


def verify_comments(page, catalog):
    soap = next(p for p in catalog['projects'] if p['path'] == 'WebServices/Basic')
    url = f"https://raw.githubusercontent.com/GuicedEE/Examples/{catalog['revision']}/{soap['path']}/{soap['primary']}"
    response = page.request.get(url)
    assert response.ok, url
    source = response.text()
    source += '\nclass Sample { String url = "https://example.org"; } // trailing\n// Use `Sample`'
    page.evaluate("""source => {
        const sample = document.createElement('wa-code-highlighter');
        sample.id = 'comment-sample';
        sample.language = 'java';
        sample.code = source;
        document.body.append(sample);
    }""", source)
    sample = page.locator('#comment-sample')
    comments = sample.locator('.line-comment')
    article = comments.first.locator('article')
    article.wait_for()
    assert comments.count() == 2
    assert article.inner_text() == 'Declare the document wrappers so CXF can load them during native startup.'
    assert comments.last.locator('article code').inner_text() == 'Sample'
    comments.first.get_by_role('button', name='Show comment source').click()
    assert '// Declare' in comments.first.inner_text()
    comments.first.get_by_role('button', name='Render comment').click()
    assert sample.evaluate("e => e.shadowRoot.querySelector('wa-copy-button').value") == source
    sample.evaluate('e => e.remove()')



def check_archive(archive, catalog, project):
    path = project['path']
    base = 'guicedee-' + path.replace('/', '-').lower() + '/'
    expected = set(catalog['shared']) | {'README.md'}
    for module in project['modules']:
        if '/' not in module:
            expected.add(module + '/pom.xml')
        else:
            dep = next(p for p in catalog['projects'] if p['path'] == module)
            expected.update(module + '/' + f for f in dep['files'])
    assert set(archive.namelist()) == {base + f for f in expected}, path
    assert archive.getinfo(base + 'mvnw').external_attr >> 16 & 0o111
    pom = archive.read(base + 'pom.xml')
    assert b'guiced.net' not in pom
    assert [e.text for e in ET.fromstring(pom).findall('{*}modules/{*}module')] == project['modules']
    assert archive.read(base + path + '/' + project['primary'])
    return {n: archive.read(n) for n in archive.namelist()}


def verify(page, base, all_downloads=False, compile_projects=False):
    root = Path(__file__).resolve().parents[1] / 'src/main/resources'
    catalog = json.loads((root / 'example-index.json').read_text(encoding='utf-8'))
    projects = catalog['projects']
    assert len(projects) == len({p['path'] for p in projects})
    errors = []
    page.on('pageerror', lambda error: errors.append(str(error)))
    page.set_default_timeout(30000)
    page.goto(base + '/platform/code-examples')
    aside = page.locator('wa-page > [slot=aside] .example-picker')
    aside.wait_for()
    links = page.locator('[slot="menu"] .navigation-section a[href^="/platform/"]').evaluate_all(
        "items => items.map(item => item.getAttribute('href'))")
    assert links[:3] == ['/platform/ai-skills', '/platform/code-examples', '/platform/for-developers'], links
    assert links.count('/platform/code-examples') == 1
    page.wait_for_function('''() => {
        const aside = document.querySelector('wa-page > [slot=aside]');
        return aside.querySelector('.example-picker').getBoundingClientRect().top === aside.getBoundingClientRect().top;
    }''')
    rows = page.locator('.example-list button')
    assert rows.count() == len(projects)
    groups = page.locator('.example-list wa-details')
    assert groups.count() == len({p['group'] for p in projects})

    def check_group(name):
        page.wait_for_function('''name => {
            const opened = [...document.querySelectorAll('.example-list wa-details')].filter(el => el.open);
            return opened.length === 1 && opened[0].querySelector('.example-group-title span').textContent.trim() === name;
        }''', arg=name)

    check_group(projects[0]['group'])
    search = page.get_by_label('Search examples', exact=True)
    assert not page.locator('#example-source').count()
    view = page.locator('main .example-workspace wa-code-highlighter').first
    assert not list((root / 'src/assets/example-projects').glob('*.zip'))
    assert not list((root / 'src/assets/example-projects').glob('*.json'))
    direct = {}

    def download(project):
        path = project['path']
        name = 'guicedee-' + path.replace('/', '-').lower()
        with page.expect_download() as event:
            page.locator('.example-actions').get_by_text('Download ZIP', exact=True).click()
        assert event.value.suggested_filename == name + '.zip'
        with ZipFile(event.value.path()) as archive:
            contents = check_archive(archive, catalog, project)
            if compile_projects:
                with TemporaryDirectory() as temp:
                    archive.extractall(temp)
                    folder = Path(temp) / name
                    wrapper = folder / ('mvnw.cmd' if os.name == 'nt' else 'mvnw')
                    wrapper.chmod(0o755)
                    subprocess.run([str(wrapper), '-B', '-ntp', '-Dmoditect.skip=true', 'compile'],
                                   cwd=folder, check=True)
            return contents

    if all_downloads or compile_projects:
        for project in projects:
            search.fill(project['path'])
            rows.first.click()
            assert page.locator('.example-actions wa-button[href*="github.com"]').get_attribute('href').endswith('/' + project['path'])
            download(project)
            print('Verified', project['path'], flush=True)
        search.fill(projects[0]['path'])
        rows.first.click()
        search.fill('')
        check_group(projects[0]['group'])

    groups.filter(has_text='Observability').locator('.example-group-title').click()
    check_group('Observability')
    groups.first.locator('button').first.wait_for(state='hidden')
    groups.filter(has_text='Security').locator('.example-group-title').click()
    check_group('Security')
    groups.filter(has_text='Observability').locator('button').first.wait_for(state='hidden')
    search.fill('kafka')
    assert rows.count() == 2
    assert groups.count() == 1
    check_group('Messaging & devices')
    search.fill('')
    check_group(projects[0]['group'])
    search.fill('missing-project')
    assert rows.count() == 0
    search.fill('kafka')
    rows.first.click()
    page.locator('.example-filename').filter(has_text='Kafka/Basic/').wait_for()
    assert 'Kafka%2FBasic' in page.url
    assert 'Kafka/Basic' in page.locator('.example-actions wa-button[href*="github.com"]').get_attribute('href')
    direct['Basic'] = download(next(p for p in projects if p['path'] == 'Kafka/Basic'))
    assert 'OrderConsumer' in view.evaluate('e=>e.code')

    def verify_fold(view):
        toggle = view.locator('.numbers button')
        toggle.wait_for()
        original = view.evaluate("e => e.shadowRoot.querySelector('wa-copy-button').value")
        assert 'import ' in original and 'import ' not in view.evaluate('e => e.code')
        assert toggle.get_attribute('aria-expanded') == 'false'
        labels = view.locator('.numbers span').all_text_contents()
        last = str(len(original.splitlines()))
        assert labels[-1] == last
        # Click the rendered summary independently of the gutter button's geometry.
        point = view.locator('code').evaluate(r"""code => {
            const nodes = document.createTreeWalker(code, NodeFilter.SHOW_TEXT);
            while (nodes.nextNode()) {
                const node = nodes.currentNode;
                const match = /\/\/ \d+ imports?\b/.exec(node.data);
                if (!match) continue;
                const range = new Range();
                range.setStart(node, match.index);
                range.setEnd(node, match.index + match[0].length);
                const rect = range.getBoundingClientRect();
                const box = code.getBoundingClientRect();
                return {x: rect.left - box.left + rect.width / 2, y: rect.top - box.top + rect.height / 2};
            }
        }""")
        assert point
        view.locator('code').click(position=point, force=True)
        view.locator('.numbers button[aria-expanded=true]').wait_for()
        assert view.evaluate('e => e.code') == original
        toggle.click()
        view.locator('.numbers button[aria-expanded=false]').wait_for()
        toggle.press('Enter')
        page.wait_for_function("e => e.shadowRoot.querySelector('.numbers button').ariaExpanded === 'true'", arg=view.element_handle())
        assert view.evaluate('e => e.code') == original
        if view.evaluate('e => e.language') == 'java':
            doc = view.locator('.javadoc').first
            doc.locator('article').wait_for()
            assert '/**' not in doc.locator('article').inner_text()
            doc.get_by_role('button', name='Show Javadoc source').press('Enter')
            assert '/**' in doc.inner_text()
            assert view.evaluate("e => e.shadowRoot.querySelector('wa-copy-button').value") == original
        # Read in one frame so a resize cannot detach labels between lookup and measurement.
        tops = view.evaluate("e => Array.from(e.shadowRoot.querySelector('.numbers').children, row => row.offsetTop)")
        assert len(tops) == int(last) and all(a < b for a, b in zip(tops, tops[1:])), tops
        end = max(i for i, line in enumerate(original.splitlines()) if line.strip().startswith('import '))
        guide = toggle.evaluate("""button => {
            const style = getComputedStyle(button, '::after');
            return button.offsetTop + parseFloat(style.top) + parseFloat(style.height);
        }""")
        assert tops[end] < guide < tops[end + 1], (guide, tops)
        if view.evaluate('e => e.language') == 'java':
            doc.get_by_role('button', name='Render Javadoc').press('Enter')
            doc.locator('article').wait_for()
        toggle.press('Space')
        page.wait_for_function("e => e.shadowRoot.querySelector('.numbers button').ariaExpanded === 'false'", arg=view.element_handle())
        assert toggle.evaluate("e => getComputedStyle(e, '::after').borderLeftStyle") == 'none'
        assert view.evaluate("e => e.shadowRoot.querySelector('wa-copy-button').value") == original

    verify_fold(view)
    verify_comments(page, catalog)

    def browse(variant, filename):
        dialog = page.locator('#example-files-dialog')
        page.locator('.example-actions').get_by_text('Browse Project', exact=True).click()
        folder = 'guicedee-kafka-' + variant.lower()
        selected = dialog.locator('.builder-file-row[aria-current="true"]')
        selected.filter(has_text='pom.xml').wait_for()
        assert selected.get_attribute('title') == folder + '/pom.xml'
        snapshots = dialog.locator('wa-checkbox').filter(has_text='Enable snapshots')
        assert not snapshots.evaluate('e => e.checked')
        snapshots.click()
        preview = dialog.locator('wa-code-highlighter')
        page.wait_for_function("e => e.code.includes('https://maven.guiced.net/snapshots/')", arg=preview.element_handle())
        with page.expect_download() as event:
            dialog.get_by_text('Download ZIP', exact=True).click()
        with ZipFile(event.value.path()) as archive:
            pom = archive.read(folder + '/pom.xml').decode()
            assert pom == preview.evaluate('e => e.code')
            repo, = ET.fromstring(pom).findall('{*}repositories/{*}repository')
            assert repo.findtext('{*}url') == 'https://maven.guiced.net/snapshots/'
            assert repo.findtext('{*}releases/{*}enabled') == 'false'
            assert repo.findtext('{*}snapshots/{*}enabled') == 'true'
        snapshots.click()
        dialog.locator('.builder-file-row').filter(has_text=filename).click()
        dialog.locator('.builder-format-status').filter(has_text='ms in WebAssembly').wait_for()
        verify_fold(dialog.locator('wa-code-highlighter'))
        assert '/Kafka/' + variant + '/' in selected.get_attribute('title')
        with page.expect_download() as event:
            dialog.get_by_text('Download ZIP', exact=True).click()
        assert event.value.suggested_filename == folder + '.zip'
        with ZipFile(event.value.path()) as actual:
            assert {n: actual.read(n) for n in actual.namelist()} == direct[variant]
        page.keyboard.press('Escape')
        dialog.locator('.builder-file-browser').wait_for(state='hidden')

    browse('Basic', 'OrderConsumer.java')
    page.locator('wa-switch[name=useKotlin]').click()
    page.locator('.example-filename').filter(has_text='Kafka/Kotlin/').wait_for()
    assert view.evaluate('e=>e.language') == 'kotlin'
    verify_fold(view)
    direct['Kotlin'] = download(next(p for p in projects if p['path'] == 'Kafka/Kotlin'))
    browse('Kotlin', 'Events.kt')
    page.reload()
    page.locator('.example-filename').filter(has_text='Kafka/Kotlin/').wait_for()
    check_group('Messaging & devices')
    for width in [1440, 1100, 1024, 390, 320]:
        page.set_viewport_size(dict(width=width, height=850))
        page.wait_for_timeout(250)
        assert page.evaluate('document.documentElement.scrollWidth <= innerWidth + 1'), width
        assert aside.is_visible() == (width >= 1100), width
    page.locator('.example-picker-toggle').click()
    search.fill('redis')
    check_group('Data & caching')
    rows.first.click()
    page.locator('.example-filename').filter(has_text='Persistence/Redis/').wait_for()
    assert not search.is_visible()
    page.wait_for_timeout(450)
    assert page.locator('.example-title').bounding_box()['y'] >= page.locator('wa-page > [slot=header]').bounding_box()['height'] - 1
    page.set_viewport_size(dict(width=1440, height=900))
    aside.wait_for()
    page.locator('main footer a[href="/platform/for-developers"]').click()
    page.wait_for_url(base + '/platform/for-developers')
    assert not page.locator('.example-picker').count()
    anchor = 'find-health-checks-microprofile-standard'
    page.goto(base + '/platform/code-examples#' + anchor)
    page.locator('#' + anchor).wait_for()
    check_group('Observability')
    search_box = page.locator('[slot="menu"] .site-search')
    search_input = search_box.locator('wa-combobox input[role=combobox]')
    for text, fragment in [('action-based routing', 'find-websockets-action-based-routing'),
                           ('distributed tracing just add', 'find-distributed-tracing-just-add-trace'),
                           ('REST endpoint standard Jakarta', 'find-rest-endpoint-standard-jakarta-annotations')]:
        search_input.fill(text)
        search_box.locator(f'[data-search-destination="platform/code-examples#{fragment}"]').click()
        page.locator('#' + fragment + '.site-search-target').wait_for()
    assert not errors, errors
    print('PASS:', len(projects), 'projects, category accordion, ZIP contents, shared project dialog, downloads, search, source switching, Kotlin, bookmarks and responsive navigation')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:4200')
    parser.add_argument('--all-downloads', action='store_true')
    parser.add_argument('--compile', action='store_true', help='Compile every isolated download with its Maven wrapper')
    args = parser.parse_args()
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        verify(browser.new_page(viewport=dict(width=1440, height=900), reduced_motion='reduce'), args.url.rstrip('/'),
               args.all_downloads, args.compile)
