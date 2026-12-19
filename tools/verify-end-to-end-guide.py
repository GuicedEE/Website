"""Check chapter links, preferences and dialogs on a running website preview."""
import sys
from playwright.sync_api import sync_playwright

base = (sys.argv[1] if len(sys.argv) > 1 else 'http://localhost:4200').rstrip('/')
guide = base + '/guides/end-to-end'
chapters = [('project-setup', 3, 1), ('rest-endpoints', 4, 12),
            ('verticle-isolation', 4, 14), ('module-deep-dives', 5, 0)]


def chapter(page, anchor, count):
    page.wait_for_function("""([id, count]) => {
        const el = document.getElementById(id);
        return el?.getClientRects().length && document.querySelectorAll('.guide-index a').length === count
            && document.querySelectorAll('[data-guide-chapter]:not([hidden])').length === 1;
    }""", arg=[anchor, count])
    page.wait_for_function("document.documentElement.scrollWidth <= innerWidth + 1")
    current = page.locator('[data-guide-chapter]:visible')
    assert not current.locator('wa-details:not(.guide-module-group):not([open])').count(), anchor
    steps = current.locator('.content-section')
    assert steps.count() > 0
    assert steps.locator('.hero-eyebrow, .section-divider').count() == 0
    headings = current.locator('.content-section > h2[data-search-anchor]')
    assert headings.count() == steps.count()
    assert current.locator('.content-section.wa-gap-l > h2 + markdown').count() == steps.count()
    assert headings.all_inner_texts() == page.locator('.guide-index a').all_text_contents()[:steps.count()]
    if anchor == 'project-setup':
        assert current.locator('#project-setup > h2#find-bom-only-what-you-need').count() == 1
    return current


def preferences(page, kotlin, gradle):
    for key, value in [('useKotlin', kotlin), ('useGradle', gradle)]:
        switch = page.locator(f'wa-switch[name={key}]')
        if switch.evaluate('el => el.checked') != value:
            switch.click()


def example(page, card, kotlin, gradle):
    card.evaluate("e => e.scrollIntoView({block:'center',behavior:'instant'})")
    card.evaluate("""e => window.exampleShown = false""")
    card.evaluate("""e => e.querySelector('wa-dialog').addEventListener('wa-after-show',
        () => window.exampleShown = true, {once:true})""")
    card.click()
    page.wait_for_function("window.exampleShown")
    dialog = card.locator('.usage-dialog[open]')
    sample = dialog.locator('wa-code-highlighter')
    sample.wait_for()
    assert sample.locator('pre, code').evaluate_all(
        "els => els.map(el => getComputedStyle(el).fontSize)") == ['11px', '11px']
    code, grammar = sample.evaluate('e => [e.code, e.language]')
    label = dialog.locator('.usage-language').inner_text().strip()
    assert code and label
    if label in ('Java', 'Kotlin'):
        assert label == ('Kotlin' if kotlin else 'Java') and grammar == label.lower()
    if 'dependencies' in dialog.get_attribute('label'):
        assert label == ('Gradle · build.gradle.kts' if gradle else 'Maven · pom.xml')
        assert ('com.guicedee:kotlin' in code if gradle else '<artifactId>kotlin</artifactId>' in code) == kotlin
    if 'jlink-image' in code:
        assert ('build/' if gradle else 'target/') + 'jlink-image' in code
    assert dialog.locator('dialog').evaluate('el => el.scrollWidth <= innerWidth')
    if kotlin:
        dialog.locator('wa-button[part=close-button]').click()
    else:
        page.keyboard.press('Escape')
    dialog.wait_for(state='detached')
    page.wait_for_function("document.activeElement?.classList.contains('usage-trigger')")


with sync_playwright() as pw, pw.chromium.launch() as browser:
    page = browser.new_page(viewport=dict(width=1440, height=900), reduced_motion='reduce')
    page.set_default_timeout(12000)
    errors = []
    page.on('pageerror', lambda e: errors.append(str(e)))
    for width in (1440, 390):
        page.set_viewport_size(dict(width=width, height=900))
        for slug, count in [('health-checks', 4), ('configuration', 5), ('persistence', 6),
                            ('event-bus', 4), ('service-discovery', 4)]:
            path = '/guides/' + slug
            page.goto(guide + '#' + slug if slug in ('health-checks','configuration','persistence')
                      else base + path, wait_until='domcontentloaded')
            page.wait_for_url(base + path)
            host = '[slot=aside]' if width >= 1100 else 'main wa-details.guide-contents'
            if width < 1100:
                page.locator(host).evaluate('e => e.open = true')
            links = page.locator(host + ' .guide-index a')
            links.last.wait_for()
            assert links.count() == count, (slug, links.all_text_contents())
            assert links.evaluate_all("els => els.every(a => a.pathname === location.pathname && document.getElementById(a.hash.slice(1)))")
            links.last.click()
            page.wait_for_function("location.hash.length > 1 && document.activeElement.id === location.hash.slice(1)")
            page.wait_for_function("document.documentElement.scrollWidth <= innerWidth + 1")
            print('PASS', width, slug, count, flush=True)
    page.set_viewport_size(dict(width=1440, height=900))
    page.goto(guide + '#persistence', wait_until='domcontentloaded')
    page.wait_for_url(base + '/guides/persistence')
    current = page.locator('main .indexed-guide')
    current.get_by_role('heading', name='Hibernate Reactive repositories with Jakarta Data').wait_for()
    for kotlin in (True, False):
        preferences(page, kotlin, False)
        samples = current.locator('#persistence wa-code-highlighter').evaluate_all(
            'els => els.map(e => e.code)')
        repository = next(code for code in samples if 'interface OrderRepository' in code)
        assert '@Repository' in repository and 'Mutiny.StatelessSession' in repository
        assert ('fun keyed(' if kotlin else 'Uni<CursoredPage<Order>> keyed(') in repository
        paging = next(code for code in samples if '_OrderRepository(session).offset' in code)
        assert 'Limit.of(10)' in paging and 'PageRequest.ofPage' in paging
        cursor = next(code for code in samples if '_OrderRepository(session).keyed' in code)
        assert 'withStatelessSession' in cursor and '_Order.id.asc()' in cursor
        assert 'nextPageRequest()' in cursor and 'previousPageRequest()' in cursor
    print('PASS #persistence reactive repositories, sorting and paging in Kotlin and Java', flush=True)
    page.goto(guide, wait_until='domcontentloaded')
    page.wait_for_function("!!customElements.get('wa-dialog')")
    for index, (anchor, count, n) in enumerate(chapters):
        current = chapter(page, anchor, count)
        print(anchor, 'desktop', current.bounding_box()['height'], flush=True)
        cards = current.locator('.usage-card')
        assert cards.count() == n, cards.count()
        for kotlin, gradle in [(False, True), (True, False), (True, True), (False, False)]:
            preferences(page, kotlin, gradle)
            if anchor == 'verticle-isolation':
                bundle = current.locator('#jlink-deployment wa-details[summary*="maven-jlink-plugin"]')
                bundle.wait_for(state='detached' if gradle else 'attached')
                if not gradle:
                    pom, commands, docker = bundle.locator('wa-code-highlighter').evaluate_all('els => els.map(e => e.code)')
                    assert '<packaging>jlink</packaging>' in pom and '<extensions>true</extensions>' in pom
                    assert 'myservice=my.service/com.example.myservice.Boot' in pom
                    assert 'bundle/target/maven-jlink/default/bin/java --validate-modules' in commands
                    assert 'COPY bundle/target/maven-jlink/default /app/jrt' in docker
            for card in cards.all():
                if kotlin == gradle and anchor != 'project-setup' and 'linked' not in card.inner_text().lower():
                    continue
                example(page, card, kotlin, gradle)
        if index + 1 < len(chapters):
            current.locator('footer a').last.click()
            if anchor == 'rest-endpoints':
                for slug in ('health-checks', 'configuration', 'persistence', 'event-bus', 'service-discovery'):
                    page.wait_for_url(base + '/guides/' + slug)
                    page.wait_for_function("document.querySelectorAll('[slot=aside] .guide-index a').length >= 4")
                    page.locator('main footer a').last.click()
        else:
            modules = current.locator('.module-choice')
            assert modules.count() == 18
            field = current.locator('.page-filter input').first
            field.fill('Kafka')
            page.wait_for_function("document.querySelectorAll('[data-page-filter-hidden]').length > 0")
            modules.filter(has_text='Kafka').first.click()
            page.locator('#module-readme-dialog[open] dialog').wait_for()
            page.keyboard.press('Escape')
    page.go_back()
    chapter(page, 'verticle-isolation', 4)
    page.go_forward()
    chapter(page, 'module-deep-dives', 5)
    page.goto(guide + '#find-kafka', wait_until='domcontentloaded')
    chapter(page, 'module-deep-dives', 5)
    page.locator('#network-modules[open] #find-kafka').wait_for()
    page.locator('.guide-index a[href$="#injection-modules"]').click()
    page.locator('#injection-modules[open]').wait_for()
    preferences(page, False, False)
    page.set_viewport_size(dict(width=320, height=844))
    for anchor, count, n in chapters:
        page.goto(guide + '#' + anchor, wait_until='domcontentloaded')
        current = chapter(page, anchor, count)
        page.wait_for_function('id => document.activeElement?.id === id', arg=anchor)
        print(anchor, 'phone', current.bounding_box()['height'], flush=True)
        assert page.locator('.guide-contents:visible').count() == 1
        if n:
            example(page, current.locator('.usage-card').first, False, False)
    assert not errors, errors
    print('PASS chapter navigation, history, examples, preferences and module filter')
