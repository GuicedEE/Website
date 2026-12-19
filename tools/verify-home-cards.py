"""Exercise the built Home guides on the local preview with Playwright."""
import sys
from playwright.sync_api import sync_playwright

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:4200").rstrip("/")
COUNTS = {
    "rest-extensions": 8, "for-developers": 3, "foundations": 7,
    "modular-design": 4, "configuration": 3, "security": 8,
    "vertx-deployment": 8, "micro-profile": 6, "telemetry": 19,
    "jlink-deployment": 6, "native-image-deployment": 2, "cloud-logging": 8,
    "home": 3, "module-categories": 17, "ai-skills": 0, "code-examples": 0,
    "full-module-catalog": 0, "full-services-catalog": 0, "webassembly-deployment": 0,
}


def check_copy(page, sample):
    # Capture the write inside the test browser without replacing the user's clipboard.
    page.evaluate("""() => {
        window.copiedSample = null;
        navigator.clipboard.writeText = async text => { window.copiedSample = text; };
    }""")
    sample.locator("wa-copy-button").click()
    page.wait_for_function("window.copiedSample !== null")
    assert page.evaluate("window.copiedSample") == sample.evaluate("el => el.fullSource()")


def check(page, route, count, kotlin=False):
    path = "/home" if route == "home" else "/platform/" + route
    page.goto(BASE + path, wait_until="domcontentloaded")
    page.wait_for_function("!!customElements.get('wa-page') && !!document.querySelector('main h1')")
    if route == "rest-extensions":
        page.wait_for_function("['wa-dialog', 'wa-details', 'wa-code-highlighter'].every(tag => customElements.get(tag))")
    cards = page.locator("main .feature-card")
    assert cards.count() == count, (route, cards.count(), count)
    if route in ("code-examples", "full-module-catalog"):
        if route == "code-examples":
            page.locator(".example-actions").get_by_text("Browse Project", exact=True).click()
        else:
            docs = page.locator("main").get_by_text("View Docs", exact=True).first
            docs.evaluate("button => button.closest('wa-details').open = true")
            docs.click()
        viewer = page.locator("wa-dialog.home-dialog[open] dialog")
        viewer.wait_for()
        page.keyboard.press("Escape")
        viewer.wait_for(state="hidden")
    if not count:
        return
    page.evaluate("""() => document.querySelectorAll('main wa-details').forEach(d => {
        if (d.querySelector('.feature-card')) d.open = true;
    })""")
    for i, card in enumerate(cards.all()):
        card.scroll_into_view_if_needed()
        card.evaluate("c => c.scrollIntoView({block:'center',behavior:'instant'})")
        if route == "module-categories":
            assert card.evaluate("c => c.classList.contains('module-choice')")
            if i == 0:
                card.click()
                page.locator("#module-readme-dialog.home-dialog[open] dialog").wait_for()
                page.keyboard.press("Escape")
                page.locator("#module-readme-dialog[open]").wait_for(state="detached")
            continue
        trigger = card.locator(".usage-trigger")
        if i == 1:
            trigger.press("Enter")
        else:
            card.click()
        dialog = card.locator("wa-dialog.home-dialog[open]")
        dialog.locator("wa-code-highlighter").wait_for()
        if route == "rest-extensions":
            dialog.locator("dialog[open]").wait_for()
        label = dialog.locator(".usage-language").inner_text().strip()
        assert label, (route, i)
        if label in ("Java", "Kotlin"):
            assert label == ("Kotlin" if kotlin else "Java"), (route, i, label)
            assert dialog.locator("wa-code-highlighter").evaluate("el => el.language") == label.lower()
        if label == "module-info.java":
            code = dialog.locator("wa-code-highlighter").evaluate("el => el.code")
            if "requires " in code:
                assert ("requires com.guicedee.kotlin;" in code) == kotlin, code
        if route == "rest-extensions" and i == 0:
            sample = dialog.locator("wa-code-highlighter")
            page.mouse.move(0, 0)
            page.wait_for_function("""() => getComputedStyle(document.querySelector(
                '.usage-dialog[open] wa-code-highlighter').shadowRoot.querySelector('wa-copy-button')).opacity === '1'""")
            check_copy(page, sample)
        assert dialog.evaluate("""d => d.querySelector('wa-code-highlighter').code.length > 0
            && d.shadowRoot.querySelector('dialog').scrollWidth <= window.innerWidth"""), route
        if route == "rest-extensions" and i == 0:
            dialog.locator("wa-button[part=close-button]").click()
        else:
            page.keyboard.press("Escape")
        dialog.wait_for(state="detached")
        page.wait_for_function("document.activeElement?.classList.contains('usage-trigger')")


def check_preferences(page, path, index):
    page.goto(BASE + path, wait_until="domcontentloaded")
    page.wait_for_function("!!customElements.get('wa-switch') && !!customElements.get('wa-dialog')")
    for kotlin, gradle in [(False, True), (False, False), (True, False), (True, True)]:
        for name, value in (("useKotlin", kotlin), ("useGradle", gradle)):
            switch = page.locator(f"wa-switch[name={name}]")
            if switch.evaluate("el => el.checked") != value:
                switch.click()
        card = page.locator("main .usage-card").nth(index)
        card.locator(".usage-trigger").click()
        dialog = card.locator("wa-dialog[open]")
        sample = dialog.locator("wa-code-highlighter")
        sample.wait_for()
        label = dialog.locator(".usage-language").inner_text().strip()
        code, grammar = sample.evaluate("el => [el.code, el.language]")
        if index == 1:
            assert label == ("Kotlin" if kotlin else "Java")
            assert ("fun hello" if kotlin else "public String hello") in code
        else:
            assert label == ("Gradle · build.gradle.kts" if gradle else "Maven · pom.xml"), label
            assert grammar == ("kotlin" if gradle else "html"), grammar
            assert ("com.guicedee:rest" if gradle else "<artifactId>rest</artifactId>") in code
            assert (("com.guicedee:kotlin:" if gradle else "<artifactId>kotlin</artifactId>") in code) == kotlin
        if page.viewport_size["width"] == 320:
            check_copy(page, sample)
            assert dialog.locator("dialog").evaluate("d => d.scrollWidth <= window.innerWidth")
            dialog.locator("wa-button[part=close-button]").click()
        else:
            page.keyboard.press("Escape")
        dialog.wait_for(state="detached")
        page.wait_for_function("document.activeElement?.classList.contains('usage-trigger')")
    print("All four preferences", path, index, flush=True)


with sync_playwright() as playwright:
    browser = playwright.chromium.launch()
    page = browser.new_page(viewport={"width": 1440, "height": 900}, reduced_motion="reduce")
    page.on("pageerror",lambda e: print(str(e)[:200],flush=True))
    page.set_default_timeout(20000)
    for route, count in COUNTS.items():
        print(route, count, flush=True)
        check(page, route, count)
    check_preferences(page, "/home", 0)
    check_preferences(page, "/home", 1)
    check_preferences(page, "/platform/modular-design", 2)
    for route, count in COUNTS.items():
        if count and route != "module-categories":
            print("Kotlin", route, flush=True)
            check(page, route, count, kotlin=True)
    page.set_viewport_size({"width": 320, "height": 844})
    check_preferences(page, "/home", 0)
    check_preferences(page, "/platform/modular-design", 2)
    for route in ("rest-extensions", "telemetry", "module-categories"):
        print("phone", route, flush=True)
        check(page, route, COUNTS[route], kotlin=True)
    browser.close()
