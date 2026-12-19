"""Check that both project dialogs download the original sources shown in the file tree."""
import argparse
from pathlib import Path
from zipfile import ZipFile

from playwright.sync_api import sync_playwright


def download(page, scope, name):
    with page.expect_download() as event:
        scope.get_by_text('Download ZIP', exact=True).click()
    assert event.value.suggested_filename == name + '.zip'
    with ZipFile(event.value.path()) as archive:
        return {path: archive.read(path) for path in archive.namelist() if not path.endswith('/')}


def verify_gutter(dialog):
    view = dialog.locator('wa-code-highlighter')
    fold = view.locator('.numbers button')
    fold.wait_for()
    assert fold.get_attribute('aria-expanded') == 'false'
    original = view.evaluate("e => e.shadowRoot.querySelector('wa-copy-button').value")
    assert 'import ' in original and 'import ' not in view.evaluate('e => e.code')
    fold.click()
    view.locator('.numbers button[aria-expanded=true]').wait_for()
    assert fold.evaluate("e => getComputedStyle(e, '::after').borderLeftStyle") == 'solid'
    assert view.evaluate('e => e.code') == original
    for button in view.locator('.javadoc button').all():
        button.click()
    assert view.locator('.numbers > *').count() == len(original.splitlines())
    fold.click()
    view.locator('.numbers button[aria-expanded=false]').wait_for()


def verify(page, base):
    page.goto(base + '/getting-started')
    page.wait_for_function("!!customElements.get('wa-switch')")
    dialog = page.locator('#hello-world-files-dialog')
    for lang, tool in [('java', 'gradle'), ('java', 'maven'), ('kotlin', 'maven'), ('kotlin', 'gradle')]:
        for name, checked in [('useKotlin', lang == 'kotlin'), ('useGradle', tool == 'gradle')]:
            switch = page.locator(f'wa-switch[name="{name}"]')
            if switch.evaluate('e => e.checked') != checked:
                switch.click()
        ext = 'kt' if lang == 'kotlin' else 'java'
        build = 'pom.xml' if tool == 'maven' else 'build.gradle.kts'
        folder = f'src/main/{lang}/com/example/hello/'
        paths = [build, 'src/main/java/module-info.java', folder + 'Boot.' + ext, folder + 'HelloResource.' + ext]
        page.get_by_text('Browse Project', exact=True).click()
        dialog.locator('.builder-file-row').filter(has_text='HelloResource.' + ext).click()
        dialog.locator('.builder-format-status').filter(has_text='ms in WebAssembly').wait_for()
        verify_gutter(dialog)
        files = download(page, dialog, 'hello-guicedee')
        assert set(files) == {'hello-guicedee/' + path for path in paths}, files.keys()
        for step, path in enumerate(paths, 1):
            content = page.locator(f'#step-{step} wa-code-highlighter').evaluate('e => e.fullSource()')
            if step == 4:
                assert 'import ' in content
            assert content and files['hello-guicedee/' + path] == content.encode(), path
            out = Path('target/hello-downloads') / (lang + '-' + tool) / path
            out.parent.mkdir(parents=True, exist_ok=True)
            out.write_bytes(content.encode())
        print('PASS:', lang, tool, flush=True)
        page.keyboard.press('Escape')
        dialog.locator('.builder-file-browser').wait_for(state='hidden')
    page.goto(base + '/builder')
    page.locator('.builder-stack-toggle').click()
    page.locator('.builder-stack').first.click()
    expected = download(page, page.locator('.builder-preview'), 'my-service')
    page.get_by_text('Browse project files', exact=True).first.click()
    dialog = page.locator('#builder-files-dialog')
    dialog.locator('.numbers span').first.wait_for()
    source = next(path for path, data in expected.items()
                  if path.endswith(('.java', '.kt')) and b'import ' in data)
    dialog.locator('.builder-file-row').filter(has_text=Path(source).name).first.click()
    dialog.locator('.builder-format-status').filter(has_text='ms in WebAssembly').wait_for()
    verify_gutter(dialog)
    assert download(page, dialog, 'my-service') == expected
    print('PASS: App Builder dialog matches Preview download')

    page.keyboard.press('Escape')
    dialog.locator('.builder-file-browser').wait_for(state='hidden')
    page.goto(base + '/builder')
    java = page.locator('wa-switch[name=useKotlin]')
    if java.evaluate('e => e.checked'):
        java.click()
    page.locator('.builder-stack-toggle').click()
    page.locator('.builder-stack').filter(has_text='Cloud Microservices').first.click()
    page.locator('wa-checkbox[name=includeModuleTemplates]').first.click()
    page.get_by_text('Browse project files', exact=True).first.click()
    dialog.locator('.builder-file-row').filter(has_text='AppReadinessCheck.java').first.click()
    dialog.locator('.builder-format-status').filter(has_text='ms in WebAssembly').wait_for()
    view = dialog.locator('wa-code-highlighter')
    doc = view.locator('.javadoc article').first
    assert 'readiness check' in doc.inner_text()
    page.context.grant_permissions(['clipboard-read', 'clipboard-write'])
    view.evaluate('''e => e.addEventListener('wa-after-hide', () => {
        e.dataset.copyTooltipClosed = 'true';
    }, {once: true})''')
    view.hover()
    view.locator('wa-copy-button').click()
    page.wait_for_function('''async () => {
        const text = await navigator.clipboard.readText();
        return text.includes('AppReadinessCheck') && text.includes('/**') && text.includes('import ');
    }''')
    dialog.get_by_text('Wrap lines', exact=True).click()
    dialog.locator('wa-code-highlighter[data-copy-tooltip-closed]').wait_for()
    dialog.get_by_text('Original', exact=True).click()
    view.locator('.numbers span').first.wait_for()
    assert not doc.count()
    dialog.get_by_text('Format', exact=True).click()
    doc.wait_for()
    assert dialog.evaluate('e => e.open')
    print('PASS: App Builder Javadoc and full source copy')

    page.keyboard.press('Escape')
    dialog.locator('.builder-file-browser').wait_for(state='hidden')
    page.locator('.builder-stack').filter(has_text='JWT REST API').first.click()
    expected = download(page, page.locator('.builder-preview'), 'my-service')
    raw = next(data.decode() for path, data in expected.items() if path.endswith('/AppRouterConfiguration.java'))
    page.get_by_text('Browse project files', exact=True).first.click()
    dialog.locator('.builder-file-row').filter(has_text='AppRouterConfiguration.java').first.click()
    status = dialog.locator('.builder-format-status')
    status.filter(has_text='ms in WebAssembly').wait_for()
    block = view.locator('.line-comment')
    block.locator('article').wait_for()
    assert block.count() == 1
    assert 'Configure your routes here\nExample:\nrouter.route(' in block.locator('article').inner_text()
    assert '\n    ctx.response()' in block.locator('article').inner_text()
    block.locator('button').click()
    assert block.inner_text().count('//') == 7
    dialog.get_by_text('Original', exact=True).click()
    view.locator('.numbers span').first.wait_for()
    assert view.evaluate('e => e.code') == raw
    assert not view.locator('.numbers button, .javadoc, .line-comment').count()
    assert view.locator('.numbers span').count() == len(raw.splitlines())
    dialog.get_by_text('Format', exact=True).click()
    status.filter(has_text='ms in WebAssembly').wait_for()
    block.locator('article').wait_for()
    view.locator('.numbers button').wait_for()
    print('PASS: JWT router grouped comments and exact original source')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:4200')
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        verify(browser.new_page(reduced_motion='reduce'), parser.parse_args().url.rstrip('/'))
