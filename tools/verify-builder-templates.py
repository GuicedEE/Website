"""Exercise every App Builder choice and IDE template against a local website build."""
import argparse
import json
import re
from pathlib import Path
from zipfile import ZipFile
from playwright.sync_api import sync_playwright

site = Path(__file__).resolve().parents[1]
catalog = json.loads((site / 'src/main/resources/builder-templates.json').read_text())
groups = catalog['groups']
templates = catalog['templates']
expected_files = {v['file'] for family in templates.values() for v in family.values()}
out = site / 'target/template-downloads'
out.mkdir(exist_ok=True, parents=True)


def verify_stack_selection(page):
    cloud = page.locator('#stack-cloud')
    modulith = page.locator('#stack-cubes')
    rest = page.locator('wa-checkbox[data-module="REST Services"]')
    tags = page.locator('.builder-selected-tags wa-tag')

    def selected():
        names = [name.strip() for name in tags.all_text_contents()]
        assert len(names) == len(set(names))
        return set(names)

    rest.evaluate('e=>e.click()')
    cloud.click()
    first = selected()
    modulith.click(modifiers=['Control'])
    combined = selected()
    assert first < combined
    assert page.locator('.builder-stack[aria-pressed=true]').count() == 2
    cloud.click(modifiers=['Control'])
    second = selected()
    assert 'Health' in first & second and first | second == combined
    cloud.click(modifiers=['Meta'])
    assert selected() == combined
    modulith.click()
    assert selected() == second
    modulith.click()
    assert selected() == {'REST Services'}
    rest.evaluate('e=>e.click()')


def verify(page, base):
    errors = []
    seen = set()
    page.on('pageerror', lambda e: errors.append(str(e)))
    page.set_default_timeout(10000)
    page.goto(base + '/builder')
    page.wait_for_function("customElements.get('wa-checkbox') && customElements.get('wa-switch') ? true : false")
    preview = page.locator('.builder-preview')
    opt = preview.locator('wa-checkbox[name=includeModuleTemplates]')
    ai = preview.locator('wa-checkbox[name=includeAiTemplates]')
    assert not ai.evaluate('e=>e.checked')
    apm = preview.locator('wa-checkbox[name=includeApmSkills]')
    dialog = page.locator('#builder-files-dialog')
    options = page.locator('wa-checkbox[data-module]')
    names = options.evaluate_all('els => els.map(e=>e.dataset.module)')
    assert len(names) == len(set(names))
    assert not (set(groups) - set(names) - {'*', 'REST + persistence'})
    assert len(names) >= 60 and 'GraphQL' in names
    assert not opt.evaluate('e=>e.checked')
    folder = 'my-service/'
    package = 'com.example.myservice'

    def download(scope):
        with page.expect_download() as pending:
            scope.get_by_text('Download ZIP', exact=True).click()
        with ZipFile(pending.value.path()) as z:
            return {f[len(folder):]: z.read(f) for f in z.namelist() if not f.endswith('/')}

    def check(lang, selected, browse=False, save=None):
        files = download(preview)
        keys = set(groups['*'])
        for name in selected:
            keys.update(groups.get(name, []))
        if {'RestService', 'PersistenceModule'} <= keys:
            keys.update(groups['REST + persistence'])
        expected = set()
        for key in keys:
            version = templates[key].get(lang, templates[key]['java'])
            seen.add(version['file'])
            path = version['path'].replace('__PACKAGE__',package.replace('.', '/'))
            root = 'templates/' if key in catalog['optional'] else 'src/main/'
            filename = root + ('kotlin/' if path.endswith('.kt') else 'java/') + path
            assert filename in files, (filename, selected)
            text = files[filename].decode()
            assert not re.search(r'\$\{[A-Z]|__(PACKAGE|DATABASE|MODULE)__|#if|#parse|#end',text), filename
            assert 'package ' + package in text, filename
            assert re.search('^package ' + re.escape(path[:path.rfind('/')].replace('/', '.')) + r';?$', text, re.M), filename
            assert filename in files['TEMPLATES.md'].decode(), filename
            expected.add(filename)
        actual = {f for f in files if f.endswith(('.java','.kt')) and not f.startswith('src/test')
                  and Path(f).name not in ('Boot.kt','Boot.java','module-info.java') and '/cluster/' not in f}
        assert actual == expected, (selected, actual ^ expected)
        assert len(expected) == len(keys)
        assert 'provides com.guicedee.client.services.lifecycle.IGuiceModule' in files['src/main/java/module-info.java'].decode()
        assert ('apm.yml' in files) == apm.evaluate('e=>e.checked')
        assert ('build.gradle.kts' in files) == page.locator('wa-switch[name=useGradle]').evaluate('e=>e.checked')
        if selected:
            guide = files['MODULES.md'].decode()
            assert all('## '+name+'\n' in guide for name in selected)
        if save:
            for name, data in files.items():
                path = out / save / name
                path.parent.mkdir(parents=True,exist_ok=True)
                path.write_bytes(data)
        if browse:
            preview.get_by_text('Browse project files',exact=True).click()
            dialog.locator('.builder-file-row').filter(has_text='TEMPLATES.md').wait_for()
            assert download(dialog) == files
            page.keyboard.press('Escape')
            dialog.locator('.builder-file-browser').wait_for(state='hidden')

    disabled = download(preview)
    assert 'TEMPLATES.md' not in disabled and not any(p.startswith('templates/') for p in disabled)
    ai.click()
    examples = download(preview)
    assert any(f.startswith('templates/java/') for f in examples)
    assert b'IGuiceModule' not in examples['src/main/java/module-info.java']
    assert not any(f.endswith('/AppModule.java') for f in examples)
    ai.click()
    opt.click()
    starters = download(preview)
    assert any(f.endswith('/AppModule.java') for f in starters)
    assert not any(f.startswith('templates/java/') for f in starters)
    ai.click()
    check('java', [], True)
    page.locator('.builder-stack-toggle').click()
    verify_stack_selection(page)
    page.locator('.builder-stack-more').click()
    stacks = page.locator('.builder-stack')
    stacks.nth(17).wait_for()
    stack_count = stacks.count()
    assert stack_count >= 18
    tool = page.locator('wa-switch[name=useGradle]')
    for lang in ['java', 'kt']:
        if lang == 'kt':
            page.locator('wa-switch[name=useKotlin]').click()
        if tool.evaluate('e=>e.checked'):
            tool.click()
        for stack in stacks.all():
            stack.click()
            selected = options.evaluate_all('els=>els.filter(e=>e.checked).map(e=>e.dataset.module)')
            assert selected
            check(lang, selected)
        stacks.last.click()
        assert not options.evaluate_all('els=>els.some(e=>e.checked)')
        print(lang,stack_count,'stacks',flush=True)
        for name, option in zip(names, options.all()):
            option.evaluate('e => e.click()')
            check(lang, [name], save=(lang+'-rest-maven' if name == 'REST Services' else None))
            option.evaluate('e => e.click()')
        print(lang,len(names),'individual choices',flush=True)
        options.evaluate_all('els=>els.forEach(e=>e.click())')
        apm.click()
        check(lang, names, True, lang+'-all-maven')
        page.locator('wa-switch[name=useGradle]').click()
        check(lang, names, True, lang+'-all-gradle')
        options.evaluate_all('els=>els.forEach(e=>e.click())')
        apm.click()
        check(lang, [])
    package = 'org.example.orders'
    page.locator('wa-input[placeholder="com.example.myservice"] input').fill(package)
    page.locator('wa-checkbox[data-module="REST Services"]').evaluate('e=>e.click()')
    check('kt', ['REST Services'], True)
    opt.click()
    ai.click()
    files = download(preview)
    assert 'TEMPLATES.md' not in files and not any(p.startswith('templates/') for p in files)
    assert seen == expected_files, expected_files - seen
    assert not errors, errors
    print('PASS:',len(seen),'templates, Maven/Gradle, APM, preview, download and opt-out')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:4200')
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        verify(browser.new_page(viewport=dict(width=1440,height=900), reduced_motion='reduce'),
               parser.parse_args().url.rstrip('/'))
