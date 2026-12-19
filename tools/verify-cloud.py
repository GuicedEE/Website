"""Check the Cloud chapters and examples on a running website preview."""
import sys
from playwright.sync_api import sync_playwright

url = (sys.argv[1] if len(sys.argv) > 1 else 'http://localhost:4200').rstrip('/') + '/cloud'


def preference(name, enabled):
    control = page.locator(f'wa-switch[name={name}]')
    if control.evaluate('el => el.checked') != enabled:
        control.click()


def check_card(card, kotlin, gradle):
    card.evaluate("el => el.scrollIntoView({block: 'center', behavior: 'instant'})")
    card.evaluate("""el => {
        window.shown = false;
        el.querySelector('wa-dialog').addEventListener('wa-after-show', () => window.shown = true, {once:true});
    }""")
    if kotlin:
        card.locator('.usage-trigger').press('Enter')
    else:
        card.locator('h3').click()
    page.wait_for_function('window.shown')
    dialog = card.locator('.usage-dialog[open]')
    labels = dialog.locator('.usage-language').all_inner_texts()
    samples = dialog.locator('wa-code-highlighter').evaluate_all("blocks => blocks.map(b => [b.language,b.code])")
    assert len(labels) == len(samples) == 2 and all(s[1] for s in samples)
    if labels[0] in ('Java', 'Kotlin'):
        assert labels[0] == ('Kotlin' if kotlin else 'Java') and samples[0][0] == labels[0].lower()
    assert labels[1] == ('Gradle · build.gradle.kts' if gradle else 'Maven · pom.xml')
    build = samples[1][1]
    assert ('implementation("com.guicedee:' in build if gradle else '<groupId>com.guicedee</groupId>' in build)
    assert ('com.guicedee:kotlin' in build if gradle else '<artifactId>kotlin</artifactId>' in build) == kotlin
    assert dialog.locator('dialog').evaluate('el => el.scrollWidth <= innerWidth')
    page.keyboard.press('Escape')
    dialog.wait_for(state='detached')
    page.wait_for_function("document.activeElement?.classList.contains('usage-trigger')")


with sync_playwright() as pw, pw.chromium.launch() as browser:
    page = browser.new_page(viewport=dict(width=1440, height=900), reduced_motion='reduce')
    page.set_default_timeout(12000)
    errors = []
    page.on('pageerror', lambda error: errors.append(str(error)))
    page.goto(url, wait_until='domcontentloaded')
    page.locator('.guide-index a').first.wait_for()
    chapters = page.locator('[data-guide-chapter]').evaluate_all(
        "cs => cs.map(c => c.querySelector('.content-section').id)")
    assert len(chapters) == 13
    ids = page.locator('main .usage-dialog').evaluate_all("ds => ds.map(d => d.id)")
    assert len(set(ids)) == len(ids) == 29
    seen = 0
    for i, anchor in enumerate(chapters):
        page.locator('#' + anchor).wait_for()
        current = page.locator('[data-guide-chapter]:visible')
        page.wait_for_function("""() => document.querySelector('.guide-index strong')?.textContent ===
            document.querySelector('[data-guide-chapter]:not([hidden])').dataset.guideChapter""")
        headings = current.locator('.content-section > h2')
        assert headings.all_inner_texts() == page.locator('.guide-index a').all_text_contents()
        if anchor == 'architecture':
            timeline = current.locator('wa-timeline[orientation=vertical]:defined')
            timeline.wait_for()
            items = timeline.locator('wa-timeline-item:defined')
            assert items.count() == 4
            assert items.locator('[slot=icon]').all_text_contents() == ['1', '2', '3', '4']
            assert items.locator('strong').all_inner_texts() == [
                'Detect the platform.', 'Register peers.', 'Check health.', 'Shut down.']
        if anchor == 'graphql-gateway':
            assert current.locator('.cloud-flow li').count() == 3
        closed = current.locator('wa-details.code-details:not([open])')
        assert closed.count() == (1 if anchor == 'downstream-health' else 0), anchor
        cards = current.locator('.usage-card').all()
        print(anchor, len(cards), round(current.bounding_box()['height']), flush=True)
        for card in cards:
            assert card.locator('.feature-card-body code.wa-body-s').count(), card.inner_text()
        modes = [(True, False), (False, True)] if anchor in ('architecture', 'installation') else []
        for kotlin, gradle in modes + [(True, True), (False, False)]:
            preference('useKotlin', kotlin)
            preference('useGradle', gradle)
            if anchor == 'installation':
                page.wait_for_function("""([kotlin, gradle]) => {
                    const [build, descriptor] = document.querySelectorAll('#installation wa-code-highlighter');
                    return build?.code?.includes('implementation(') === gradle &&
                        build.code.includes(gradle ? 'com.guicedee:kotlin' : '<artifactId>kotlin</artifactId>') === kotlin &&
                        descriptor?.code?.includes('requires com.guicedee.kotlin;') === kotlin;
                }""", arg=[kotlin, gradle])
            for card in cards:
                check_card(card, kotlin, gradle)
        seen += len(cards)
        if i + 1 < len(chapters):
            current.locator('footer a').last.click()
    assert seen == 29
    page.set_viewport_size(dict(width=320, height=844))
    for anchor in chapters:
        page.goto(url + '#' + anchor, wait_until='domcontentloaded')
        page.wait_for_function("id => document.activeElement?.id === id", arg=anchor)
        page.locator('.guide-contents').wait_for()
        assert page.evaluate('document.documentElement.scrollWidth <= innerWidth + 1'), anchor
        if anchor in ('configuration', 'graphql-gateway'):
            check_card(page.locator('[data-guide-chapter]:visible .usage-card').last, False, False)
    for bookmark in ['find-platform-auto-detection', 'find-consul-integration', 'find-graphql-schema-stitching',
                     'find-downstream-health-aggregation', 'find-ready-to-build']:
        page.goto(url + '#' + bookmark, wait_until='domcontentloaded')
        page.wait_for_function("id => document.activeElement?.id === id", arg=bookmark)
        assert page.locator('#' + bookmark).is_visible()
    assert not errors, errors
    print('PASS Cloud navigation, examples, highlighting, preferences and mobile bookmarks')
