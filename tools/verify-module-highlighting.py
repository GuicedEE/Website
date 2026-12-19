"""Check rendered Web Awesome JPMS tokens in the generated website."""
import argparse
from playwright.sync_api import sync_playwright

ROUTES = {
    'platform/micro-profile': 1, 'platform/for-developers': 1,
    'platform/vertx-deployment': 1, 'getting-started#step-2': 1,
    'home': 1, 'guides/end-to-end': 1, 'cloud': 3, 'capabilities': 2, 'services': 1,
}

DIALOGS = [
    ('foundations', 'JPMS Level 3', ['module', 'requires', 'exports'], 'example.orders.api'),
    ('foundations', 'SPI + ClassGraph', ['provides', 'with'], 'example.store.StorePrices'),
    ('modular-design', 'Choose your modules', ['requires'], 'com.guicedee.rest'),
    ('cloud-logging', 'Log4JConfigurator SPI', ['provides', 'with'], 'example.OrdersLogging'),
]

# The kit paints ranges with the CSS Custom Highlight API, without token spans.
HIGHLIGHTED = """([count, kotlin, selector, directives, name]) => {
    const blocks = [...document.querySelectorAll(selector || 'main wa-code-highlighter')]
        .filter(el => el.language === 'jpms');
    return blocks.length === count && blocks.every(el => {
        const code = el.shadowRoot?.querySelector('code');
        const tokens = key => Array.from(CSS.highlights.get(key) || [])
            .filter(range => code?.contains(range.startContainer)).map(range => range.toString());
        const keywords = tokens('wa-keyword');
        const names = tokens('wa-type');
        if (directives) return directives.every(word => keywords.includes(word)) && names.includes(name);
        return names.length && (keywords.includes('requires')
            ? names.includes('com.guicedee.kotlin') === kotlin
            : keywords.includes('provides') && keywords.includes('with'));
    });
}"""


def verify(page, base):
    page.set_default_timeout(15000)
    for route, title, directives, name in DIALOGS:
        page.goto(f'{base}/platform/{route}', wait_until='domcontentloaded')
        page.wait_for_function("!!customElements.get('wa-dialog') && !!customElements.get('wa-card')")
        page.get_by_role('button', name='View example for ' + title, exact=True).click()
        dialog = page.locator('wa-dialog.usage-dialog[open]')
        dialog.locator('.usage-language').wait_for()
        assert dialog.locator('.usage-language').inner_text().strip() == 'module-info.java'
        page.wait_for_function(HIGHLIGHTED, arg=[
            1, False, 'wa-dialog.usage-dialog[open] wa-code-highlighter', directives, name])
        print(f'PASS dialog {title}', flush=True)

    for route, count in ROUTES.items():
        page.goto(f'{base}/{route}', wait_until='domcontentloaded')
        page.wait_for_function(HIGHLIGHTED, arg=[count, False])
        page.locator('wa-switch[name=useKotlin]').click()
        page.wait_for_function(HIGHLIGHTED, arg=[count, True])
        page.locator('wa-switch[name=useKotlin]').click()
        page.wait_for_function(HIGHLIGHTED, arg=[count, False])
        print(f'PASS {route} (blocks={count})', flush=True)

    page.goto(f'{base}/platform/code-examples', wait_until='domcontentloaded')
    page.get_by_label('Search examples', exact=True).fill('kafka')
    page.locator('.example-list button').first.click()
    page.locator('.example-filename').filter(has_text='Kafka/Basic/').wait_for()
    page.locator('.example-actions').get_by_text('Browse Project', exact=True).click()
    dialog = page.locator('#example-files-dialog')
    dialog.locator('.builder-file-row').filter(has_text='module-info.java').first.click()
    dialog.locator('.builder-format-status').filter(has_text='ms in WebAssembly').wait_for()
    page.wait_for_function(HIGHLIGHTED, arg=[1, False, '#example-files-dialog wa-code-highlighter'])
    print('PASS formatted project browser descriptor')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:4200')
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        verify(browser.new_page(viewport=dict(width=1440, height=900), reduced_motion='reduce'),
               parser.parse_args().url.rstrip('/'))
