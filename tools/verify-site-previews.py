"""Exercise shared code enhancements across generated routes and dynamic samples."""
import argparse
import re
from pathlib import Path
from playwright.sync_api import sync_playwright


def verify(page, base):
    errors = []
    page.on('pageerror', lambda error: errors.append(str(error)))
    page.set_default_timeout(15000)
    page.goto(base + '/platform/configuration')
    sample = page.locator('wa-details[summary^="Google Cloud Secret Manager"] wa-code-highlighter').first
    sample.scroll_into_view_if_needed()
    for language, count in [('java', 3), ('kotlin', 2)]:
        if language == 'kotlin':
            page.locator('wa-switch[name=useKotlin]').click()
        toggle = sample.get_by_role('button', name=f'Expand {count} imports')
        toggle.wait_for()
        original = sample.evaluate('e => e.fullSource()')
        assert original.startswith('import com.google.cloud.secretmanager')
        assert sample.evaluate('e => e.language') == language
        assert sample.evaluate("e => e.shadowRoot.querySelector('wa-copy-button').value") == original
        toggle.click()
        sample.get_by_role('button', name=f'Collapse {count} imports').wait_for()
        assert sample.evaluate('e => e.code') == original
        page.set_viewport_size(dict(width=375, height=830))
        assert page.evaluate('document.documentElement.scrollWidth <= innerWidth + 1')
        sample.get_by_role('button', name=f'Collapse {count} imports').click()
        page.set_viewport_size(dict(width=1440, height=900))
    page.locator('wa-switch[name=useKotlin]').click()
    root = Path(__file__).resolve().parents[1]
    templates = root / 'target/webroot/guicedee-website/src/app/com/guicedee/website/pages'
    routes = []
    for template in sorted(templates.glob('*/*.html')):
        if '<wa-code-highlighter' not in template.read_text(encoding='utf-8'):
            continue
        src = root / 'src/main/java/com/guicedee/website/pages' / (template.stem + '.java')
        routes.append(re.search(r'@NgRoutable\(path = "([^"]+)"', src.read_text(encoding='utf-8'))[1])
    assert 'platform/configuration' in routes
    total = 0
    for route in routes:
        page.goto(base + '/' + route, wait_until='domcontentloaded')
        page.wait_for_function("document.querySelector('.website-content, .home-page, main h1') && !!customElements.get('wa-page')")
        page.evaluate("document.querySelectorAll('main .code-details').forEach(d => d.open = true)")
        if route == 'platform/foundations':
            page.locator('main .usage-trigger').first.click()
            page.locator('.usage-dialog[open] wa-code-highlighter .numbers').first.wait_for()
        if route == 'builder':
            page.locator('.builder-stack-toggle').click()
            page.locator('.builder-stack').first.click()
            page.get_by_text('Browse project files', exact=True).first.click()
            page.locator('#builder-files-dialog wa-code-highlighter .numbers').first.wait_for()
        page.wait_for_function("""() => [...document.querySelectorAll('wa-code-highlighter')].every(e =>
            e.shadowRoot?.querySelectorAll('.numbers').length === 1 &&
            (!e.code || !e.clientWidth || e.shadowRoot.querySelector('.numbers').childElementCount > 0))""")
        count = page.locator('wa-code-highlighter').count()
        total += count
        print(route, count, flush=True)
    assert not errors, errors
    print('PASS:', len(routes), 'routes,', total, 'mounted previews')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://127.0.0.1:4200')
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        verify(browser.new_page(viewport=dict(width=1440, height=900), reduced_motion='reduce'), parser.parse_args().url.rstrip('/'))

