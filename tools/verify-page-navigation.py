"""Check all page trees, section links, filters and legacy URLs in Chromium."""
import argparse
import json
from pathlib import Path
from playwright.sync_api import sync_playwright

COUNTS = {'home': 24, 'builder': 0, 'releases': 6, 'getting-started': 9,
          'guides/end-to-end': 21, 'capabilities': 26, 'modules': 13,
          'services': 15, 'cloud': 17, 'environment-variables': 30}


def verify_getting_started(page, base):
    page.goto(base + '/getting-started', wait_until='domcontentloaded')
    page.wait_for_function("!!customElements.get('wa-details')")
    chapters = page.locator('main .chapter-guide > [data-guide-chapter]:visible')
    links = page.locator('[slot="menu"] [data-navigation-route="getting-started"] .navigation-section > a')
    assert links.count() == 9
    for index in range(9):
        anchor = links.nth(index).get_attribute('href').split('#')[1]
        if index:
            chapters.locator('footer a').last.click()
        chapters.locator('#' + anchor).wait_for()
        assert chapters.count() == 1
        assert chapters.locator('wa-details').evaluate_all('items => items.every(el => el.open)')
    chapters.locator('footer a').first.click()
    chapters.locator('#what-just-happened').wait_for()
    links.nth(3).click()
    chapters.locator('#step-2').wait_for()
    page.reload(wait_until='domcontentloaded')
    chapters.locator('#step-2').wait_for()
    builder = '#jetbrains-plugin-widget + wa-button'
    page.set_viewport_size({'width': 390, 'height': 844})
    page.locator('main ' + builder).wait_for()
    page.set_viewport_size({'width': 1440, 'height': 1100})
    page.locator('[slot="aside"] ' + builder).click()
    page.wait_for_url(base + '/builder')
    print('Checked Getting Started chapters and responsive App Builder link', flush=True)


def verify_properties(page, base):
    page.goto(base + '/environment-variables', wait_until='domcontentloaded')
    root = page.locator('guicedee-environment-variables')
    root.locator('#rest-cors table').wait_for(state='attached')
    sections = root.locator('.content-section').evaluate_all('items => items.map(item => item.id)')
    assert len(sections) == COUNTS['environment-variables']
    assert sections[-2:] == ['configuration-search-order', 'annotation-text-across-modules']
    for slot in ['menu', 'navigation']:
        branch = page.locator(f'[slot="{slot}"] [data-navigation-route="environment-variables"]')
        assert 'All Properties' in branch.locator(':scope > a').text_content()
        links = branch.locator('a[href*="#"]').evaluate_all('items => items.map(a => a.hash.slice(1))')
        assert links == sections, links

    tables = root.locator('table').evaluate_all("""tables => tables.map(table =>
        Array.from(table.rows, row => Array.from(row.cells, cell => cell.textContent.trim())))""")
    assert tables
    mappings = {}
    for headings, *rows in tables:
        column = headings.index('Annotation equivalent')
        assert rows
        for row in rows:
            assert len(row) == len(headings), row
            assert row[column].startswith('@') or row[column] == 'No annotation equivalent', row
            mappings[row[0]] = row[column]
    for key, member in [('ENABLED', 'enabled'), ('ALLOWED_ORIGINS', 'allowedOrigins'),
                        ('ALLOWED_METHODS', 'allowedMethods'), ('ALLOWED_HEADERS', 'allowedHeaders'),
                        ('ALLOW_CREDENTIALS', 'allowCredentials'), ('MAX_AGE', 'maxAgeSeconds')]:
        assert mappings['REST_CORS_' + key] == '@Cors.' + member
    assert mappings['JSON_MAX_STRING_LENGTH'] == 'No annotation equivalent'
    print('Checked', len(tables), 'property tables and', sum(len(t)-1 for t in tables), 'rows', flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:4200')
    parser.add_argument('--output', type=Path, default=Path('target/page-navigation'))
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    base = args.url.rstrip('/')
    evidence, errors = [], []
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        page = browser.new_page(viewport={'width': 1440, 'height': 1100}, reduced_motion='reduce')
        page.set_default_timeout(15000)
        page.on('pageerror', lambda error: errors.append(str(error)))

        def node(route, slot='menu'):
            return page.locator(f'[slot="{slot}"] .page-navigation[data-navigation-route="{route}"]')

        def all_expanded():
            page.wait_for_function('''() => ['menu', 'navigation'].every(slot => {
                const tree = document.querySelector(`[slot="${slot}"] .site-navigation-tree`);
                const branches = tree?.querySelectorAll('wa-tree-item:has(> wa-tree-item)');
                return tree?.querySelectorAll('.page-navigation').length === 10
                    && branches.length > 10 && [...branches].every(item => item.expanded);
            })''')

        def active(route):
            all_expanded()
            page.wait_for_function('''route => ['menu','navigation'].every(slot => {
                const links = [...document.querySelectorAll(`[slot="${slot}"] .page-navigation > a[aria-current="page"]`)];
                return links.length === 1 && links[0].getAttribute('routerlink') === '/' + route;
            })''', arg=route)
            if route not in {'builder', 'getting-started', 'guides/end-to-end', 'capabilities', 'modules', 'cloud'}:
                assert page.locator('wa-page > [slot="aside"]:visible, .page-aside:visible').count() == 0
            assert '(aside:' not in page.url
            page.wait_for_function('document.documentElement.scrollWidth <= innerWidth + 1')

        def destination(route, anchor):
            page.wait_for_function('id => document.activeElement?.id === id', arg=anchor)
            active(route)
            assert page.url.endswith('#' + anchor), page.url
            target = page.locator(f'wa-page > main [id="{anchor}"]')
            assert target.is_visible(), (route, anchor)
            box = target.bounding_box()
            header_bottom = page.locator('wa-page > [slot="header"]').bounding_box()
            minimum = header_bottom['y'] + header_bottom['height'] if header_bottom else 0
            assert box['y'] >= minimum - 2 and box['y'] < page.viewport_size['height'] - 30, (route, anchor, box, minimum)
        verify_properties(page, base)
        verify_getting_started(page, base)

        # Every old aside link exists exactly once in its page, with matching menus.
        for route, count in COUNTS.items():
            page.goto(base + '/' + route, wait_until='domcontentloaded')
            active(route)
            links = node(route).locator('.navigation-section > a')
            assert links.count() == count, (route, links.count(), count)
            hrefs = links.evaluate_all('es => es.map(e => e.getAttribute("href"))')
            assert node(route, 'navigation').locator('.navigation-section > a').evaluate_all('es => es.map(e => e.getAttribute("href"))') == hrefs
            for href in hrefs:
                if href.startswith('/guides/') and '#' not in href:
                    assert route == 'guides/end-to-end'
                    continue
                if href.startswith('/platform/'):
                    assert route == 'home'
                    continue
                anchor = href.split('#')[1]
                assert page.locator(f'wa-page > main [id="{anchor}"]').count() == 1, (route, anchor)
            if count:
                anchors = [i for i, href in enumerate(hrefs) if '#' in href]
                for index in sorted({anchors[0], anchors[len(anchors) // 2], anchors[-1]}):
                    anchor = hrefs[index].split('#')[1]
                    link = links.nth(index)
                    link.click()
                    destination(route, anchor)
            evidence.append({'route': route, 'sectionLinks': count})
            print('Checked', route, count, flush=True)

        def topic(path):
            page.wait_for_url(base + '/' + path)
            all_expanded()
            page.wait_for_function("""path => document.querySelectorAll('main footer.platform-footer').length === 1
                && document.querySelectorAll('.page-navigation a[aria-current="page"][href="/' + path + '"]').length === 2
                && document.documentElement.scrollWidth <= innerWidth + 1""", arg=path)
            assert page.locator('main h1').first.is_visible()
            assert page.locator('link[rel=canonical]').get_attribute('href') == 'https://guicedee.com/' + path

        page.goto(base + '/home', wait_until='domcontentloaded')
        active('home')
        topics = node('home').locator('a[href^="/platform/"]').evaluate_all('links => links.map(a => a.pathname.slice(1))')
        assert len(set(topics)) == 23
        for slot in ('menu', 'navigation'):
            group = node('home', slot).locator('[data-navigation-group="home:rest-services"]')
            assert group.locator('a').evaluate_all('links => links.map(a => a.pathname)') == [
                '/platform/rest-' + slug for slug in ('services', 'orders', 'retries', 'extensions', 'client', 'cors')]
        assert topics[topics.index('platform/full-module-catalog') + 1] == 'platform/full-services-catalog'
        assert not page.locator('main .home-platform-section').count()
        for slug, anchor in [('orders', 'build-an-orders-api'), ('retries', 'handle-retried-orders'),
                             ('extensions', 'choose-a-rest-extension'), ('client', 'call-an-inventory-service'),
                             ('cors', 'allow-browser-requests')]:
            page.goto(base + '/platform/rest-services#find-' + anchor, wait_until='domcontentloaded')
            page.wait_for_url(base + '/platform/rest-' + slug + '#find-' + anchor)
            page.wait_for_function('id => document.activeElement.id === id', arg='find-' + anchor)
        page.goto(base + '/home', wait_until='domcontentloaded')
        active('home')
        for slot in ('menu', 'navigation'):
            routes = page.locator(f'[slot="{slot}"] .page-navigation').evaluate_all(
                'nodes => nodes.map(node => node.dataset.navigationRoute)')
            assert routes[:3] == ['home', 'builder', 'releases'], routes
        node('builder').locator(':scope > a').click()
        page.wait_for_url(base + '/builder')
        active('builder')
        assert page.locator('.page-navigation a[aria-current="page"][href="/builder"]').count() == 2
        page.go_back()
        active('home')
        for path in topics:
            node('home').locator(f'a[href="/{path}"]').click()
            topic(path)
        page.goto(base + '/capabilities#full-module-catalog', wait_until='domcontentloaded')
        topic('platform/full-module-catalog')
        modules = page.locator('main wa-details')
        assert modules.count() > 0 and modules.evaluate_all('es => es.every(e => e.open === false)')
        assert modules.last.get_attribute('summary') == 'Optional CDI bridge'
        field = page.locator('main .page-filter input')
        field.fill('com.guicedee:rabbitmq')
        page.locator('main [data-page-filter-hidden]').first.wait_for(state='attached')
        rabbit = page.locator('main wa-details[summary*="RabbitMQ"]').first
        rabbit.locator('[part~=header]').click()
        rabbit.get_by_text('View Docs', exact=True).wait_for(state='visible')
        page.locator('main footer a[href="/platform/module-categories"]').click()
        topic('platform/module-categories')
        page.go_back()
        topic('platform/full-module-catalog')
        page.locator('main footer a[href="/platform/full-services-catalog"]').click()
        topic('platform/full-services-catalog')
        services = page.locator('main .services-catalog wa-details')
        assert services.count() > 0 and services.evaluate_all('es => es.every(e => e.open === false)')
        field = page.locator('main .page-filter input')
        field.fill('org.postgresql.jdbc')
        page.wait_for_function("document.querySelectorAll('main .services-catalog wa-details:not([data-page-filter-hidden])').length === 1")
        postgres = page.locator('main wa-details[summary="postgresql"]')
        postgres.locator('h3').click()
        postgres.get_by_text('org.postgresql.jdbc', exact=True).wait_for(state='visible')
        page.locator('main footer a[href="/platform/configuration"]').click()
        topic('platform/configuration')
        print('Checked platform pages, catalog filter, footer links and history', flush=True)

        # All groups remain open through keyboard and search navigation.
        page.goto(base + '/capabilities', wait_until='domcontentloaded')
        active('capabilities')
        def group(key, slot='menu'):
            return node('capabilities', slot).locator(f'[data-navigation-group="capabilities:{key}"]')

        assert node('capabilities').locator(':scope > .navigation-group').count() == 5
        assert node('capabilities').locator('.navigation-group-label').all_text_contents() == [
            'Core & configuration', 'Web & security', 'REST APIs', 'Security',
            'Data & messaging', 'Messaging', 'Cloud & deployment',
            'Runtime topology', 'Deployment targets', 'Observability & resilience']
        group('operations').press('ArrowLeft')
        all_expanded()
        assert group('operations').locator('.navigation-section').first.is_visible()
        group('web').locator('a[href="/capabilities#http-server"]').click()
        destination('capabilities', 'http-server')
        page.goto(base + '/capabilities#modular-sdks', wait_until='domcontentloaded')
        destination('capabilities', 'modular-sdks')
        page.reload(wait_until='domcontentloaded')
        destination('capabilities', 'modular-sdks')
        search = page.locator('[slot="menu"] .site-search')
        search.locator('wa-combobox input[role=combobox]').fill('Production resilience')
        result = search.locator('[data-search-destination^="capabilities#"]').first
        result.wait_for(state='visible')
        search_anchor = result.get_attribute('data-search-destination').split('#')[1]
        result.click()
        page.wait_for_function('id => document.activeElement.id === id', arg=search_anchor)
        all_expanded()
        page.go_back()
        destination('capabilities', 'modular-sdks')
        page.goto(base + '/releases', wait_until='domcontentloaded')
        active('releases')
        for slot in ('menu', 'navigation'):
            links = node('releases', slot).locator('.navigation-section > a')
            assert links.all_text_contents() == [
                'v2.8.0-SNAPSHOT', 'v2.7.0', 'v2.6.0', 'v2.5.1', 'v2.5.0', '…']
            assert links.first.get_attribute('href') == '/releases#v2-8-0'
        preview = page.locator('#v2-8-0')
        assert preview.locator('.hero-eyebrow').text_content().strip() == 'v2.8.0-SNAPSHOT'
        assert 'com.guicedee:bom:2.8.0-SNAPSHOT' in preview.inner_text()
        assert 'Jakarta Data' in preview.inner_text()
        preview.locator('a[href="/guides/end-to-end#persistence"]').wait_for()
        assert 'Restart in the same JVM' in page.locator('#v2-7-0').inner_text()
        assert page.locator('#v2-7-0').count() == 1
        assert 'com.guicedee:bom:2.7.0' in page.locator('#v2-7-0').inner_text()
        print('Checked release versions, nested groups, keyboard, deep links and search navigation', flush=True)

        # Page and group headings stay open when using the keyboard.
        page.goto(base + '/home', wait_until='domcontentloaded')
        active('home')
        for route in ['home', 'services', 'getting-started']:
            node(route).press('ArrowLeft')
            all_expanded()
            assert node(route).locator('.navigation-section').first.is_visible()
        node('services').locator('a[href="/services#hibernate"]').press('Enter')
        destination('services', 'hibernate')
        page.reload(wait_until='domcontentloaded')
        destination('services', 'hibernate')
        node('modules').locator(':scope > a').click()
        active('modules')
        page.go_back()
        destination('services', 'hibernate')
        page.evaluate('window.scrollTo(0,0)')
        node('services').locator('a[href="/services#hibernate"]').click()
        page.wait_for_function("document.querySelector('#hibernate').getBoundingClientRect().top < 250")

        print('Checked fully expanded navigation, keyboard and history', flush=True)

        # The removed sidebar filters remain usable and section links clear filtering.
        for route, query, anchor in [('modules', 'RabbitMQ', 'core-modules'),
                                     ('services', 'Firebase', 'hibernate'),
                                     ('environment-variables', 'GUICEDEE_LOG_LEVEL', 'metrics')]:
            page.goto(base + '/' + route, wait_until='domcontentloaded')
            active(route)
            field = page.locator('wa-page > main .page-filter input')
            field.fill(query)
            page.locator('[data-page-filter-hidden]').first.wait_for(state='attached')
            field.fill('')
            page.wait_for_function("document.querySelectorAll('[data-page-filter-hidden]').length === 0")
            field.fill(query)
            page.locator('[data-page-filter-hidden]').first.wait_for(state='attached')
            node(route).locator(f'a[href="/{route}#{anchor}"]').click()
            destination(route, anchor)
            assert field.input_value() == ''
            assert page.locator('[data-page-filter-hidden]').count() == 0

        print('Checked all three page filters', flush=True)

        # Old named-outlet bookmarks normalize to the same page and section.
        for route in ['home', 'getting-started', 'guides/end-to-end', 'capabilities', 'modules', 'services', 'cloud', 'environment-variables']:
            page.goto(base + '/' + route + f'(aside:{route})?from=bookmark', wait_until='domcontentloaded')
            active(route)
            assert '?from=bookmark' in page.url

        print('Checked legacy bookmarks', flush=True)

        for width, height in [(1440,1100), (1024,1000), (390,844)]:
            page.set_viewport_size({'width':width,'height':height})
            page.goto(base + '/services', wait_until='domcontentloaded')
            active('services')
            mobile = page.locator('wa-page').get_attribute('view') == 'mobile'
            slot = 'navigation' if mobile else 'menu'
            if mobile:
                page.locator('[slot="navigation-toggle"] wa-button').click()
                page.wait_for_timeout(400)
            for branch in ('home', 'services'):
                assert node(branch, slot).evaluate('''item => {
                    const children = item.shadowRoot.querySelector('[part~="children"]');
                    const line = getComputedStyle(children);
                    return parseFloat(line.borderInlineStartWidth) > 0 && children.clientHeight > 0;
                }'''), (branch, width)
            node('services', slot).locator('a[href="/services#hibernate"]').scroll_into_view_if_needed()
            page.screenshot(path=str(args.output / f'services-{width}.png'))
            footer = page.locator(f'[slot="{slot}"] .navigation-footer')
            footer.locator('.nav-developer-profile').scroll_into_view_if_needed()
            assert footer.locator('h2').all_text_contents() == ['Built on', 'About the Author']
            assert footer.locator('h2').evaluate_all('''headings => headings.every(h => {
                const style = getComputedStyle(h);
                return style.borderTopWidth === '1px' && style.borderTopStyle === 'solid';
            })''')
            page.screenshot(path=str(args.output / f'footer-{width}.png'))
            node('cloud', slot).locator('a[href="/cloud#configuration"]').click()
            destination('cloud', 'configuration')
            assert not page.locator('wa-page').evaluate('e => e.navOpen')
            if mobile:
                page.locator('[slot="navigation-toggle"] wa-button').click()
                page.wait_for_timeout(400)
            node('environment-variables', slot).locator(':scope > a').click()
            active('environment-variables')
            if mobile:
                page.locator('[slot="navigation-toggle"] wa-button').click()
                page.wait_for_timeout(400)
            node('environment-variables', slot).locator('a[href="/environment-variables#mcp"]').click()
            destination('environment-variables', 'mcp')
            page.goto(base + '/home#rest-services', wait_until='domcontentloaded')
            topic('platform/rest-services')
            if mobile:
                page.locator('[slot="navigation-toggle"] wa-button').click()
                page.wait_for_timeout(400)
            page.screenshot(path=str(args.output / f'explore-{width}.png'))
            node('home', slot).locator('a[href="/platform/for-developers"]').click()
            topic('platform/for-developers')
            assert not page.locator('wa-page').evaluate('e => e.navOpen')
            page.goto(base + '/capabilities#modular-sdks', wait_until='domcontentloaded')
            destination('capabilities', 'modular-sdks')
            if mobile:
                page.locator('[slot="navigation-toggle"] wa-button').click()
                page.wait_for_timeout(400)
            group('cloud:targets', slot).scroll_into_view_if_needed()
            page.screenshot(path=str(args.output / f'capabilities-{width}.png'))
            group('cloud', slot).locator('a[href="/capabilities#webassembly"]').click()
            destination('capabilities', 'webassembly')
            assert not page.locator('wa-page').evaluate('e => e.navOpen')
            if mobile:
                page.locator('[slot="navigation-toggle"] wa-button').click()
                page.wait_for_timeout(400)
            node('releases', slot).locator(':scope > a').click()
            active('releases')
            page.wait_for_timeout(400)
            if mobile:
                page.locator('[slot="navigation-toggle"] wa-button').click()
                page.wait_for_timeout(400)
            page.screenshot(path=str(args.output / f'releases-{width}.png'))
            node('releases', slot).locator('a[href="/releases#v2-7-0"]').click()
            destination('releases', 'v2-7-0')
            evidence.append({'width':width, 'slot':slot, 'allBranchesOpen':True})
            print('Checked viewport', width, flush=True)
        assert errors == [], errors
        (args.output / 'verification.json').write_text(json.dumps(evidence, indent=2) + '\n')
        print(f'PASS: {len(COUNTS) + len(topics)} pages, {sum(COUNTS.values()) - len(topics)} section links, fully expanded navigation, '
              'direct/repeat/search-compatible navigation, filters, legacy URLs, keyboard, reload/back and mobile drawer')


if __name__ == '__main__':
    main()
