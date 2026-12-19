"""Exercise the version popover against a built Guiced website."""
import argparse
from zipfile import ZipFile

from playwright.sync_api import expect, sync_playwright


def verify(page, base):
    badge = page.locator('#version-badge')
    options = page.locator('.version-panel > button')
    release = '2.7.0'
    snapshot = '2.8.0-SNAPSHOT'
    repository = 'https://maven.guiced.net/snapshots/'

    def visit(path):
        page.goto(base + path, wait_until='domcontentloaded')
        page.wait_for_function("!!customElements.get('wa-popover')")
        expect(badge).to_be_visible()

    def select(index, version):
        badge.click()
        options.nth(index).click()
        expect(options.nth(index)).to_have_attribute('aria-pressed', 'true')
        expect(badge).to_contain_text(version)
        if index == 1:
            page.get_by_role('button', name='Close version selector').click()
        else:
            page.keyboard.press('Escape')
        expect(options.first).to_be_hidden()

    visit('/getting-started')
    expect(badge).to_contain_text(release)
    select(1, snapshot)
    sample = page.locator('#step-1 wa-code-highlighter').first
    for gradle in (True, False):
        switch = page.locator('wa-switch[name=useGradle]')
        if switch.evaluate('e => e.checked') != gradle:
            switch.click()
        code = sample.evaluate('e => e.fullSource?.() ?? e.code')
        assert snapshot in code and release not in code and repository in code, code

    visit('/platform/full-module-catalog')
    expect(badge).to_contain_text(snapshot)
    coordinate = page.locator('.coordinate-copy').first
    expect(coordinate).to_be_attached()
    assert coordinate.evaluate('e => e.value').endswith(':' + snapshot)
    visit('/platform/telemetry')
    expect(page.locator('main')).to_contain_text('com.guicedee:bom:' + snapshot)

    visit('/platform/code-examples?example=Rest/Basic')
    with page.expect_download() as event:
        page.locator('.example-actions').get_by_text('Download ZIP', exact=True).click()
    with ZipFile(event.value.path()) as archive:
        poms = [archive.read(f).decode() for f in archive.namelist() if f.endswith('/pom.xml')]
        assert len(poms) >= 2 and all(release not in pom for pom in poms)
        assert any(snapshot in pom and repository in pom for pom in poms)

    visit('/builder')
    page.locator('.builder-stack-toggle').click()
    page.locator('.builder-stack').first.click()
    for gradle in (False, True):
        switch = page.locator('wa-switch[name=useGradle]')
        if switch.evaluate('e => e.checked') != gradle:
            switch.click()
        with page.expect_download() as event:
            page.locator('.builder-preview').get_by_text('Download ZIP', exact=True).click()
        with ZipFile(event.value.path()) as archive:
            suffix = '/build.gradle.kts' if gradle else '/pom.xml'
            build = archive.read(next(f for f in archive.namelist() if f.endswith(suffix))).decode()
            assert snapshot in build and repository in build and release not in build, build

    visit('/getting-started')
    select(0, release)
    code = sample.evaluate('e => e.fullSource?.() ?? e.code')
    assert release in code and snapshot not in code and repository not in code
    page.reload(wait_until='domcontentloaded')
    expect(badge).to_contain_text(release)


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('base_url')
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch()
        verify(browser.new_page(), parser.parse_args().base_url.rstrip('/'))
        browser.close()
