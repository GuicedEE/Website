"""Verify live Java/Kotlin switching across the Home navigation in Chromium."""
import argparse
from playwright.sync_api import sync_playwright


def verify(page, base):
    page.goto(base + '/home')
    links = page.locator('[slot=menu] a[href^="/platform/"]')
    links.first.wait_for(state='attached')
    routes = ['/home'] + links.evaluate_all('links => links.map(a => a.pathname)')
    assert len(routes) >= 19
    language = page.locator('wa-switch[name=useKotlin]')
    tool = page.locator('wa-switch[name=useGradle]')
    samples = page.locator('main wa-code-highlighter')

    def snapshot():
        return samples.evaluate_all('els => els.map(e => [e.language, e.code])')

    def toggle(switch):
        switch.click()
        page.evaluate('() => new Promise(done => requestAnimationFrame(() => requestAnimationFrame(done)))')

    changed = 0
    for route in routes:
        page.goto(base + route, wait_until='domcontentloaded')
        page.wait_for_function("""() => document.querySelector('main h1') &&
            customElements.get('wa-switch') && [...document.querySelectorAll('main wa-code-highlighter')]
            .every(e => e.code)""")
        assert not language.evaluate('e => e.checked')
        java = snapshot()
        toggle(language)
        kotlin = snapshot()
        assert len(java) == len(kotlin), route
        for (grammar, original), (selected, code) in zip(java, kotlin):
            if grammar != 'java':
                continue
            if 'package-info.java' in original:
                assert original == code
            elif 'requires ' in original and 'com.guicedee.' in original and 'opens ' in original:
                assert selected == 'java' and code.count('requires com.guicedee.kotlin;') == 1, route
            else:
                assert selected == 'kotlin' and code != original, (route, original[:60])
                changed += 1
        if route == '/platform/modular-design':
            assert 'com.guicedee:kotlin:' in kotlin[0][1]
            toggle(tool)
            assert '<artifactId>kotlin</artifactId>' in snapshot()[0][1]
            toggle(tool)
        toggle(language)
        assert snapshot() == java, route
    print(f'PASS: {len(routes)} Home routes, {changed} application examples switched both ways')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:4200')
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        verify(browser.new_page(reduced_motion='reduce'), parser.parse_args().url.rstrip('/'))
