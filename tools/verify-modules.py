"""Check the complete Modules reference on a running website preview."""
import sys
from playwright.sync_api import sync_playwright

url = (sys.argv[1] if len(sys.argv) > 1 else 'http://localhost:4200').rstrip('/') + '/modules'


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
    for coordinate in card.locator('.coordinate-copy').evaluate_all('es => es.map(e => e.value)'):
        group, artifact = coordinate.split(':')
        assert (coordinate in build if gradle else
                f'<artifactId>{artifact}</artifactId>' in build and f'<groupId>{group}</groupId>' in build)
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
    assert len(chapters) == 12
    field = page.locator('.page-filter input')
    for query, count in [('RabbitMQ', 1), ('com.guicedee:consul', 2), ('zzznosuchmodule', 0)]:
        field.fill(query)
        page.wait_for_function("""n => document.querySelector('.module-guide[data-filtering]') &&
            [...document.querySelectorAll('.module-card')].filter(el => el.getClientRects().length).length === n""", arg=count)
        assert page.locator('.module-status').inner_text()
    field.fill('')
    page.locator('#core-modules').wait_for()
    assert not page.locator('[data-page-filter-hidden]').count()
    page.route('https://raw.githubusercontent.com/**', lambda route: route.fulfill(
        status=200, content_type='text/plain', headers={'Access-Control-Allow-Origin': '*'},
        body='# Module README fixture'))
    page.locator('#core-modules [slot=footer] wa-button').first.click()
    page.locator('#module-readme-dialog[open] dialog[open]').wait_for()
    page.locator('#module-readme-dialog').get_by_text('Module README fixture', exact=True).wait_for()
    assert not page.locator('.usage-dialog[open]').count()
    page.keyboard.press('Escape')
    page.locator('#module-readme-dialog[open]').wait_for(state='detached')
    seen = 0
    for i, anchor in enumerate(chapters):
        page.locator('#' + anchor).wait_for()
        current = page.locator('[data-guide-chapter]:visible')
        page.wait_for_function("""() => document.querySelector('.guide-index strong')?.textContent ===
            document.querySelector('[data-guide-chapter]:not([hidden])').dataset.guideChapter""")
        headings = current.locator('.content-section > h2')
        assert headings.all_inner_texts() == page.locator('.guide-index a').all_text_contents()
        assert current.locator('wa-details.code-details[open]').count() == headings.count()
        cards = current.locator('.module-card').all()
        print(anchor, len(cards), round(current.bounding_box()['height']), flush=True)
        modes = [(True, False), (False, True)] if i == 0 else []
        for kotlin, gradle in modes + [(True, True), (False, False)]:
            preference('useKotlin', kotlin)
            preference('useGradle', gradle)
            for card in cards:
                check_card(card, kotlin, gradle)
        seen += len(cards)
        if i + 1 < len(chapters):
            current.locator('footer a').last.click()
    assert seen == 34
    page.set_viewport_size(dict(width=320, height=844))
    for anchor in chapters:
        page.goto(url + '#' + anchor, wait_until='domcontentloaded')
        page.wait_for_function("id => document.activeElement?.id === id", arg=anchor)
        page.locator('.guide-contents').wait_for()
        assert page.evaluate('document.documentElement.scrollWidth <= innerWidth + 1'), anchor
        if anchor in ('web-rest', 'discovery-modules'):
            check_card(page.locator('[data-guide-chapter]:visible .module-card').last, False, False)
    assert not errors, errors
    print('PASS module examples, preferences, chapters, filter, documentation and phone layout')
