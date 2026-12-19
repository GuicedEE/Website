"""Verify opt-in APM dependencies in App Builder previews and downloads."""
import argparse
from pathlib import Path
from zipfile import ZipFile

import yaml
from playwright.sync_api import sync_playwright


def verify(page, base):
    page.goto(base + '/builder')
    page.wait_for_function("!!customElements.get('wa-checkbox')")
    skills = page.locator('wa-checkbox[name=includeApmSkills]')
    dialog = page.locator('#builder-files-dialog')
    manifest = 'my-service/apm.yml'

    def check(expected=None):
        with page.expect_download() as download:
            page.locator('.builder-preview').get_by_text('Download ZIP', exact=True).click()
        with ZipFile(download.value.path()) as archive:
            assert (manifest in archive.namelist()) == bool(expected)
            if expected:
                source = archive.read(manifest).decode()
                config = yaml.safe_load(source)
                deps = config['dependencies']['apm']
                assert all(d['marketplace'] == 'guicedee-ai-rules' for d in deps)
                assert sorted(d['name'] for d in deps) == sorted('guicedee-' + name for name in expected), deps
                out = Path('target/apm-check')
                out.mkdir(parents=True, exist_ok=True)
                (out / 'apm.yml').write_text(source)
        page.get_by_text('Browse project files', exact=True).first.click()
        dialog.locator('.builder-file-browser').wait_for()
        row = dialog.locator('.builder-file-row').filter(has_text='apm.yml')
        assert row.count() == int(bool(expected))
        if expected:
            row.click()
            page.wait_for_function("text => document.querySelector('#builder-files-dialog wa-code-highlighter').code === text", arg=source)
            dialog.locator('pre').filter(has_text='guicedee-inject').wait_for()
        page.keyboard.press('Escape')
        dialog.locator('.builder-file-browser').wait_for(state='hidden')

    check()
    skills.click()
    check(['inject'])
    runtime = page.locator('wa-select[label="Runtime target"]')
    wasm = page.locator('wa-checkbox[name=includeWebAssemblySkill]')
    for target, expected in [('native', ['native-image']), ('jlink', ['jlink']), ('jvm', [])]:
        runtime.evaluate('e => e.open = true')
        runtime.locator(f'wa-option[value="{target}"]').click()
        check(['inject', *expected])
        wasm.click()
        check(['inject', *expected, 'webassembly'])
        wasm.click()
    page.locator('.builder-stack-toggle').click()
    page.locator('.builder-stack-more').click()
    page.get_by_text('Serial Device Gateway', exact=True).click()
    check(['inject', 'cerial', 'websockets', 'rabbitmq', 'health'])
    page.locator('wa-switch[name=useGradle]').click()
    page.locator('wa-switch[name=useKotlin]').click()
    page.get_by_text('Modulith', exact=True).click()
    page.locator('.builder-selected-tags wa-tag').filter(has_text='Health').locator('[part=remove-button]').click()
    check(['inject', 'rest', 'openapi', 'swagger-ui', 'persistence'])
    skills.click()
    check()
    print('PASS: APM opt-in, stack changes, duplicate skills, manual removal, preview and ZIP')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:4200')
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        verify(browser.new_page(reduced_motion='reduce'), parser.parse_args().url.rstrip('/'))
