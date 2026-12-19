"""Exercise the Capabilities chapters and all their example cards on the local preview."""
import sys
from playwright.sync_api import sync_playwright

url = (sys.argv[1] if len(sys.argv) > 1 else 'http://localhost:4200').rstrip('/') + '/capabilities'


def preference(page, name, value):
    switch = page.locator(f'wa-switch[name={name}]')
    if switch.evaluate('el => el.checked') != value:
        switch.click()


def verify_sample(dialog, kotlin, gradle):
    key = dialog.get_attribute('id')
    label = dialog.locator('.usage-language').inner_text().strip()
    sample = dialog.locator('wa-code-highlighter')
    count = sample.count()
    grammar, code = sample.evaluate('e => [e.language, e.code]')
    assert count == 1 and code and label, (key, count, label)
    if label in ('Java', 'Kotlin'):
        assert label == ('Kotlin' if kotlin else 'Java') and grammar == label.lower(), key
    if label.startswith(('Gradle', 'Maven')):
        assert label.startswith('Gradle' if gradle else 'Maven'), key
        if 'Shell' not in label:
            assert ('com.guicedee:kotlin' in code if gradle else '<artifactId>kotlin</artifactId>' in code) == kotlin, key
    if 'jlink-image' in code:
        assert ('build/' if gradle else 'target/') + 'jlink-image' in code, key


with sync_playwright() as pw, pw.chromium.launch() as browser:
    page = browser.new_page(viewport=dict(width=1440, height=900), reduced_motion='reduce')
    page.context.grant_permissions(['clipboard-read', 'clipboard-write'])
    page.set_default_timeout(15000)
    errors = []
    page.on('pageerror', lambda error: errors.append(str(error)))
    page.goto(url, wait_until='domcontentloaded')
    page.wait_for_function("!!customElements.get('wa-dialog') && !!customElements.get('wa-code-highlighter')")
    page.locator('.guide-index a').first.wait_for()
    ids = page.locator('main .usage-dialog').evaluate_all('ds => ds.map(d => d.id)')
    assert len(ids) == len(set(ids)) == 137
    anchors = page.locator('[data-guide-chapter]').evaluate_all(
        "chapters => chapters.map(c => c.querySelector('.content-section').id)")
    assert len(anchors) == 22
    seen = 0
    for i, anchor in enumerate(anchors):
        page.wait_for_function("""id => document.getElementById(id).getClientRects().length &&
            document.querySelectorAll('[data-guide-chapter]:not([hidden])').length === 1 &&
            document.querySelector('.guide-index strong')?.textContent ===
                document.getElementById(id).parentElement.dataset.guideChapter""", arg=anchor)
        chapter = page.locator('[data-guide-chapter]:visible')
        assert not chapter.locator('wa-details.code-details:not([open])').count(), anchor
        assert chapter.locator('.content-section > h2').all_inner_texts() == page.locator('.guide-index a').all_text_contents()
        assert page.evaluate('document.documentElement.scrollWidth <= innerWidth + 1')
        cards = chapter.locator('.usage-card')
        print(anchor, cards.count(), round(chapter.bounding_box()['height']), flush=True)
        if anchor == 'observability':
            copy = chapter.locator('wa-copy-button.coordinate-copy').first
            copy.click()
            page.wait_for_function("async () => (await navigator.clipboard.readText()) === 'com.guicedee:health'")
            assert not page.locator('.usage-dialog[open]').count()
        # The first pair contains both a source example and a dependency example.
        checks = []
        if i == 0:
            checks.extend((k, g, cards.all()[:2]) for k, g in [(True, True), (False, True), (True, False)])
        if anchor == 'jlink-deployment':
            checks.append((True, True, cards.all()))
        checks.append((False, False, cards.all()))
        for kotlin, gradle, subset in checks:
            preference(page, 'useKotlin', kotlin)
            preference(page, 'useGradle', gradle)
            for card in subset:
                card.evaluate("e => e.scrollIntoView({block:'center',behavior:'instant'})")
                card.evaluate("""e => {
                    window.exampleShown = false;
                    e.querySelector('wa-dialog').addEventListener('wa-after-show',
                        () => window.exampleShown = true, {once:true});
                }""")
                card.click()
                page.wait_for_function("window.exampleShown")
                dialog = card.locator('.usage-dialog[open]')
                dialog.locator('wa-code-highlighter').wait_for()
                assert dialog.locator('dialog').evaluate('el => el.scrollWidth <= innerWidth')
                verify_sample(dialog, kotlin, gradle)
                page.keyboard.press('Escape')
                dialog.wait_for(state='detached')
                page.wait_for_function("document.activeElement?.classList.contains('usage-trigger')")
                if not kotlin and not gradle:
                    seen += 1
        if i + 1 < len(anchors):
            chapter.locator('footer a').last.click()
    assert seen == 137
    page.set_viewport_size(dict(width=320, height=844))
    preference(page, 'useKotlin', True)
    preference(page, 'useGradle', True)
    for anchor in anchors:
        page.goto(url + '#' + anchor, wait_until='domcontentloaded')
        page.wait_for_function('id => document.activeElement?.id === id', arg=anchor)
        page.locator('.guide-contents').wait_for()
        assert page.evaluate('document.documentElement.scrollWidth <= innerWidth + 1'), anchor
        if anchor in ['kafka', 'modular-sdks']:
            card = page.locator('[data-guide-chapter]:visible .usage-card').first
            card.locator('.usage-trigger').press('Enter')
            dialog = card.locator('.usage-dialog[open]')
            dialog.locator('wa-code-highlighter').wait_for()
            verify_sample(dialog, True, True)
            assert dialog.locator('dialog').evaluate('el => el.scrollWidth <= innerWidth')
            dialog.locator('wa-button[part=close-button]').click()
            dialog.wait_for(state='detached')
    for anchor in ['find-platform-capabilities', 'find-rabbitmq', 'find-apache-kafka', 'find-ibm-mq']:
        page.goto(url + '#' + anchor, wait_until='domcontentloaded')
        page.wait_for_function('id => document.activeElement?.id === id', arg=anchor)
    assert not errors, errors
    print('PASS Capabilities chapters, dialogs, preferences and mobile bookmarks')
