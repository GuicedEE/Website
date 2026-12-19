"""Check desktop and mobile reading indexes on Home guides."""
import argparse
from playwright.sync_api import sync_playwright

GUIDES = {'for-developers': 3, 'module-categories': 4, 'configuration': 11,
          'telemetry': 5, 'rest-services': 5, 'rest-orders': 4, 'rest-retries': 4,
          'rest-extensions': 3, 'rest-client': 4, 'rest-cors': 4, 'jlink-deployment': 5,
          'webassembly-deployment': 8, 'vertx-deployment': 6}


def verify(page, base):
    page.set_default_timeout(9000)
    errors = []
    page.on('pageerror', lambda error: errors.append(str(error)))
    for slug, count in GUIDES.items():
        url = base + '/platform/' + slug
        page.goto(url, wait_until='domcontentloaded')
        desktop = page.locator('[slot=aside] .guide-index a')
        desktop.first.wait_for()
        assert desktop.count() == count, (slug, desktop.all_text_contents())
        assert page.locator('.guide-index').count() == 1
        assert desktop.evaluate_all("""links => links.every(link =>
            document.getElementById(link.hash.slice(1))?.textContent === link.textContent)""")
        if slug == 'configuration':
            assert desktop.all_text_contents()[-6:] == [
                'Keep secrets secure', 'Azure Key Vault', 'Google Cloud Secret Manager',
                'AWS Secrets Manager', 'HashiCorp Vault Agent', 'Kubernetes Secrets']
        if slug == 'jlink-deployment':
            assert desktop.all_text_contents()[:2] == ['Maven JLink Plugin', 'ModiTect']
        if slug.startswith('rest-'):
            page.wait_for_function("!!customElements.get('wa-details')")
            examples = page.locator('main wa-details.code-details')
            expected = {'rest-services': 5, 'rest-orders': 3, 'rest-retries': 2,
                        'rest-extensions': 0, 'rest-client': 2, 'rest-cors': 3}
            assert examples.count() == expected[slug], (slug, examples.count())
            assert examples.evaluate_all('items => items.every(example => example.open)'), slug
        sizes = []
        for width, height in [(1440, 900), (390, 844)]:
            page.set_viewport_size(dict(width=width, height=height))
            page.wait_for_timeout(450)
            sizes.append(round(page.locator('.indexed-guide').bounding_box()['height'] / height, 1))
            if width == 390:
                page.locator('.guide-contents').wait_for()
                page.locator('.guide-contents').locator('[part~=header]').click()
                links = page.locator('main .guide-index a')
            else:
                links = desktop
            links.first.wait_for()
            page.wait_for_timeout(300)
            assert page.evaluate('document.documentElement.scrollWidth <= innerWidth + 1'), (slug,width)
            if width == 1440:
                if slug == 'configuration':
                    page.locator('main wa-details.code-details:visible').evaluate_all(
                        'examples => examples.forEach(example => example.open = true)')
                    page.wait_for_timeout(400)
                for i in range(count):
                    item = links.nth(i)
                    dest = item.evaluate('e => e.hash')
                    item.click()
                    page.wait_for_function("id => document.activeElement === document.querySelector(id)", arg=dest)
                    page.wait_for_function("""id => {
                        const active = document.querySelector('.guide-index a[aria-current="location"]');
                        const heading = document.querySelector(id);
                        const header = document.querySelector('wa-page > [slot=header]');
                        const gap = heading.getBoundingClientRect().top - header.getBoundingClientRect().bottom;
                        const atEnd = scrollY + innerHeight >= document.documentElement.scrollHeight - 2;
                        return active?.hash === id && gap >= -1 && (gap <= 24 || atEnd);
                    }""", arg=dest)
                    assert page.locator(dest).evaluate("""heading => {
                        const style = getComputedStyle(heading);
                        const ctx = document.createElement('canvas').getContext('2d');
                        ctx.fillStyle = style.backgroundColor;
                        ctx.fillRect(0, 0, 1, 1);
                        const alpha = ctx.getImageData(0, 0, 1, 1).data[3] / 255;
                        return heading.matches(':is(h2, h3.guide-subsection).site-search-target') &&
                            style.outlineStyle === 'none' && alpha > 0 && alpha <= 0.08;
                    }"""), (slug, dest, 'pointer highlight')
                if slug == 'configuration':
                    page.locator('main wa-details.code-details:visible').evaluate_all(
                        'examples => examples.forEach(example => example.open = false)')
                    page.wait_for_timeout(400)
                    for item in reversed(links.all()[-5:]):
                        item.click()
                        page.wait_for_function("hash => document.querySelector('.guide-index a[aria-current]')?.hash === hash",
                                               arg=item.evaluate('e => e.hash'))
                links.first.press('Enter')
                page.wait_for_function("""() => {
                    const heading = document.querySelector('.indexed-guide h2.site-search-target:focus-visible');
                    return heading && getComputedStyle(heading).outlineStyle !== 'none';
                }""")
            link = links.nth(8 if slug == 'configuration' else 1)
            anchor = link.evaluate('e => e.hash')
            link.click()
            page.wait_for_url(url + anchor)
            page.wait_for_function("""id => {
                const target = document.querySelector(id);
                const top = target.getBoundingClientRect().top;
                const header = document.querySelector('wa-page > [slot=header]');
                return document.activeElement === target && top >= header.getBoundingClientRect().bottom - 1 && top < innerHeight
            }""", arg=anchor)
        page.set_viewport_size(dict(width=320,height=844))
        page.wait_for_function('document.documentElement.scrollWidth <= innerWidth + 1')
        page.set_viewport_size(dict(width=1440,height=900))
        desktop.first.wait_for()
        page.reload(wait_until='domcontentloaded')
        page.wait_for_function("id => document.activeElement === document.querySelector(id)", arg=anchor)
        page.evaluate("window.scrollTo(0, document.body.scrollHeight)")
        page.wait_for_function("() => document.querySelector('.guide-index a:last-child').hasAttribute('aria-current')")
        print(slug, count, sizes, flush=True)
    page.locator('main footer a[href="/platform/micro-profile"]').click()
    page.wait_for_url(base + '/platform/micro-profile')
    page.locator('.guide-index').wait_for(state='detached')
    assert not errors, errors
    print("PASS: all section links, mobile navigation, bookmarks, scroll tracking and route cleanup")


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:4200')
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        verify(browser.new_page(viewport=dict(width=1440,height=900), reduced_motion='reduce'),
               parser.parse_args().url.rstrip('/'))
