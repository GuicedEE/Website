# Home navigation and page design

Home is the working reference for GuicedEE website contributors. Its section styling and navigation are in place. The reading-length review is still open. Use this guide when planning the next category, and finish reviewing Home before applying the pattern across the site.

## Decide where a reader should land

**Keep one reader task on a page.** A visitor should be able to reach the answer from the menu, understand what to do, and follow the next relevant link without scrolling past unrelated topics.

| When a reader wants to… | Use | Home example |
| --- | --- | --- |
| Jump to a short part of the same introduction | A section link with a stable fragment | `/home#how-it-works` |
| Learn, implement or deploy something independently | A page under the same navigation branch, with its own URL, title and footer | `/platform/webassembly-deployment` |
| Choose between approaches | A short overview with links to the individual guides | JLink, Native Image and WebAssembly each have their own guide |
| Look up a dependency or setting | A filter near the start of a dedicated reference or reference section | Full module catalog, Full services catalog, Telemetry |
| Inspect optional evidence or a longer example | A labelled `wa-details` or a bounded viewer inside the relevant section | CDI benchmark setup, project files |

Keep a short sequence together when the reader needs every step to reach one result. Split at a change of purpose, audience or deliverable. A setup walkthrough, a comparison, and a complete settings reference are three different reasons to visit. Link directly from the step that needs more detail.

### Check length before polishing

1. Write the question the page answers in one sentence. Put the answer, primary action or first useful example near the top.
2. Read the headings alone. If two headings could each be a useful bookmark for a separate visit, consider giving each a route. If readers must scroll past a complete catalog to reach the next step, move the catalog out.
3. Check the default view at desktop **and** phone widths. Count the space occupied by open examples, tables and stacked cards. Review the reading effort inside carousels and scrollers separately.
4. Shorten repeated explanations first. Split independent tasks next. Keep font size, whitespace and code legibility intact. Collapsing every example or putting the whole article inside another scroller still leaves the same reading problem.
5. For a long lookup page, test a concrete search from the top. Can a reader locate one artifact, copy its coordinates and return to their task without scanning every entry?

### Local reading-length review

Approximate page heights in screens, measured in Chromium with Java and Gradle selected, default disclosures and no filters. The indexed REST guides were measured on 19 December 2026. Other measurements are from 18 and 19 December. Use these measurements to prioritise review. There is no fixed screen count. A guide can be short and confusing, or long and easy to search.

| Page | Desktop 1440 × 900 | Phone 390 × 844 | What to review |
| --- | ---: | ---: | --- |
| Home | 2.0 | 3.2 | Keep the introduction compact. Review each benchmark slide separately. |
| Code examples | 1.7 | 2.1 | One project at a time. Check the file viewer and filtered list separately. |
| For developers | 3.4 | 4.8 | Keep the trial, the binding and the first endpoint easy to revisit. |
| Module categories | 3.9 | 7.3 | Check how many stacked cards a reader passes before reaching a category. |
| Configuration | 5.5 | 8.8 | Check whether advanced examples obscure the basic defaults and overrides. |
| REST services | 3.4 | 4.8 | Compare text, JSON and error responses. |
| Orders API | 2.6 | 3.6 | Check the resource and the replacement list method. |
| Order retries | 2.1 | 3.1 | Compare a replay with a conflicting request. |
| REST extensions | 1.9 | 3.6 | Check the eight example dialogs separately. |
| REST client | 1.7 | 2.5 | Follow the request ID through the stock check. |
| Browser access (CORS) | 2.1 | 2.9 | Compare the configured origins and the preflight response. |
| Vert.x deployment | 4.8 | 7.2 | Start with the listener and keep the provider implementations optional. |
| Telemetry | 5.0 | 8.8 | Check the journey from first trace to verification past the settings reference. |
| Full module catalog | 1.8 | 3.3 | Entries start closed. Filtering still matches Maven coordinates. With all entries open this measured 5.0 and 11.1 screens. |
| Full services catalog | 3.4 | 6.8 | Entries start closed. Filtering still matches JPMS names inside them. With all entries open this measured 9.7 and 21.3 screens. |

To repeat the measurement, open a page at the stated viewport, wait for fonts and components to settle, then run this in the browser console. It measures the rendered content area divided by the viewport height. It excludes the site header and the hidden extent of scrollable panels.

```js
const page = document.querySelector('main .home-page-layout, main .platform-guide')
console.log((page.getBoundingClientRect().height / window.innerHeight).toFixed(1))
```

## Give feature cards a useful next step

Use `usageCard` for plain copy or `usageCardHtml` for inline markup. Tell readers where to use the example and what to check. The card and its **View example** button open the same Web Awesome dialog. Keep the example independent of the surrounding page so readers can close it and compare adjacent options.

Follow the [dialog styling and preference guide](styling.md) for the shared helpers and test matrix. Pass `sourceUsage(java, kotlin)` for application code and `buildUsage(maven, gradle, kotlinMaven, kotlinGradle)` for dependencies. Use `moduleUsage(descriptor)` for module declarations with dependencies and `fixedUsage(directive, "jpms")` for a standalone provider. Keep package annotations in `package-info.java` for both languages. Check the filename label and syntax colours after reopening the dialog.

Module categories already have a documentation viewer. The card opens that viewer and the example icon keeps its separate destination. Telemetry settings show a concrete environment assignment or annotation. Keep catalog filters, project browsers and existing disclosures as their own controls. The two WebAssembly benchmark summaries report results alongside the slide’s existing links.

Run `python tools/verify-home-cards.py` against the built preview on port 4200, or supply its base URL as the first argument. Update the route inventory when adding a Home guide.

Use the shared `home-dialog` class for the header, close control and backdrop of Home viewers. Example dialogs pair the language label with the highlighter’s copy control. Keep that action visible on touchscreens and pass the original source to the highlighter so wrapping never changes the copied text.

## Section indexes for longer guides

Use **On this page** when readers need to jump between several sections of one task. For example, a developer may return to Browser access (CORS) to check a preflight request. An index lets them go straight to the headers. If they need a new project or a separate deployment path, give that task its own route first.

| Page pattern | Right aside | Small screens |
| --- | --- | --- |
| Short introduction or single task | Leave the reading column available | Keep the introduction and primary action visible |
| Long guide with several related steps | Show a section index with the current section highlighted | Put the same links in one collapsed Web Awesome disclosure below the banner |
| Collection of working examples | Keep the searchable category picker | Move the picker above the selected example |
| Interactive builder or guided setup | Keep the preview or setup widget | Preserve its existing inline flow |
| Large catalog | Start categories closed and keep filtering available | Check filtering and wrapping with long artifact names |

### Highlighting a section

Keep the current location visible in **On this page** with a quiet row and a brand-coloured leading edge. In the article, keep the heading’s existing accent line. When a reader clicks or taps a section link, give the heading a temporary 6% brand tint without a box around it. Keyboard navigation adds a visible focus ring. Keep focus on the destination so the reader can continue from there.

Reuse the `.indexed-guide h2.site-search-target` and `:focus-visible` rules in [features.css](../src/main/resources/src/assets/features.css) for every branch. The same rules cover the desktop aside and the mobile disclosure. Leave the stronger search highlight available for other results.

After rebuilding, run `python tools/verify-guide-index.py --url http://localhost:4200` against the served site. Check the last section by mouse and the first by keyboard. The active row should follow scrolling even after the heading tint clears.

### Applying the pattern to another navigation branch

1. Inventory the visitor tasks and existing bookmarks. Plan the branch order, dedicated routes and previous/next links together. Keep the branch menu for destinations and the right index for sections of the current destination.
2. Use a single `.indexed-guide` wrapper with a direct `.page-intro-banner` child. The indexed Home guides opt in through `platformPage` in [WebsitePage.java](../src/main/java/com/guicedee/website/pages/WebsitePage.java). A different branch can apply the same class to its own guide layout. Keep its own navigation parent and route. Give each route one owner of the aside.
3. Create section titles with `headingText("h2", "l", ...)`. Use short task labels that work as links. Give examples, steps within a task and card titles lower heading levels. The index reads the rendered H2 labels in order, skipping the banner and disclosure contents. Check the generated `find-` fragments against existing bookmarks when renaming headings.
4. Keep the main route in [site search](../src/main/java/com/guicedee/website/SiteSearchIndex.java). [Navigation](../src/main/resources/site-navigation-methods.ts) reuses search anchors, moves the same links at 1100 px and marks the current section with `aria-current="location"`. [Fragment handling](../src/main/resources/site-search-methods.ts) accounts for the live header height and focuses the heading. The [shared styles](../src/main/resources/src/assets/features.css) provide the brand rule, quiet active row and wrapping labels.
5. Start with a useful request and an expected result. Name any application-specific types the reader needs to supply. Pair success and failure cases. Link to a matching project with `/platform/code-examples?example=Rest%2FBinding` or the relevant catalog path. Use `optionalSourceExample` for longer Java/Kotlin alternatives that can start closed. Keep the explanation and expected result outside the disclosure.
6. Add the new route and expected sections to [the index checks](../tools/verify-guide-index.py). Exercise a direct bookmark, repeat click, scroll to the end, mobile expansion and navigation away. Check the header clearance with wrapped controls and verify that the next route regains its own aside. Measure reading length with the mobile index closed.

## Long guides with nested menus

The [End-to-End Guide](../src/main/java/com/guicedee/website/pages/EndToEndGuidePage.java) keeps a single route and its original section bookmarks. It shows one chapter at a time. Use this approach for a sequential walkthrough when readers often need to switch between steps. Use independent routes for topics that stand on their own, as Home does.

| Chapter | Entry point | Scope |
| --- | --- | --- |
| Build the service | `/guides/end-to-end#project-setup` | Dependencies, module descriptor and bootstrap |
| Expose an API | `#rest-endpoints` | Resource, security, CORS and outbound calls |
| Connect the service | `#health-checks` | Health, configuration and persistence |
| Run and deploy | `#verticle-isolation` | Worker pools, logging, runtime image and lifecycle |
| Module deep-dives | `#module-deep-dives` | Filterable module documentation in four expandable groups |

Use a `chapter-guide indexed-guide` layout with a direct banner and one `data-guide-chapter` wrapper per chapter. Keep a stable section ID on every destination. Render the first chapter by default. The shared navigation resolves a bookmark or a search heading to its containing chapter before it measures the page, opens disclosures or restores focus. The aside lists the current chapter only. Below 1100 px those links move into **On this page**. Previous and next links use the same fragments as the menu.

When the open menu becomes hard to scan, group related destinations under another named branch. For example, **Capabilities → Cloud & deployment → Deployment targets** contains JLink and WebAssembly. [SiteNavigation](../src/main/java/com/guicedee/website/SiteNavigation.java) builds each path from its parent and the group key. Keep keys unique among siblings and reserve the colon for the path separator. Keep the entire hierarchy visible while the current link changes. Desktop and drawer navigation use the same path.

Run `python tools/verify-end-to-end-guide.py` and `python tools/verify-page-navigation.py` against the local preview. Check chapter changes, direct links into nested groups, search, Back and Forward, keyboard focus, both header switches, and narrow layouts. Keep [dialog examples](styling.md) specific to the selected step and keep module documentation and example links independent.

### Capabilities

The [Capabilities page](../src/main/java/com/guicedee/website/pages/CapabilitiesPage.java) groups 26 destinations into 22 chapters under five branches. The REST APIs, Security, Messaging, Runtime topology and Deployment targets branches each have their own submenu. Keep related steps together when readers need both. Give independent providers, brokers and deployment targets their own chapter when stacked cards make the phone view long.

Use the shared `guideStep` and `chapter` helpers. Each topic derives its previous and next links from the first section ID of its neighbours. Preserve existing fragments such as `#messaging` for RabbitMQ. Keep the menu in the same order as the chapters. Only the visible chapter contributes headings to the aside and mobile index.

Run `python tools/verify-capabilities.py` and `python tools/verify-page-navigation.py` against the preview. The first check opens every example, checks the language and build combinations on representative cards, and follows narrow-screen bookmarks. The second checks the menu tree, search, history and drawer.

### Modules

The [module reference](../src/main/java/com/guicedee/website/pages/ModulesPage.java) uses the same chapter helpers as Capabilities. Web & REST, Data & persistence and Integration have submenus. Keep module coordinates, the example repository link and README access independent of the card’s example dialog.

Filtering spans all chapters. Show matching cards and their section titles together, keep the index in sync and omit the chapter footer and code viewers while filtering. Clearing the field restores the bookmarked chapter. Following a section link clears the filter.

Run `python tools/verify-modules.py` against the preview after changing the cards or module groups. The test checks examples, build coordinates, keyboard activation, compact navigation and the README control using a local response fixture.

### Cloud

The [Cloud guide](../src/main/java/com/guicedee/website/pages/CloudPage.java) has six branches and 13 chapters. Keep the service registry, client discovery, gateway configuration and health checks independently reachable. Preserve both the section fragment and the original search heading when changing a title.

Use short numbered steps for sequences that need to wrap on a phone. Check diagrams after following a chapter link as well as on a direct load. A diagram measured while its chapter is hidden can render at the wrong size.

Run `python tools/verify-cloud.py`, `python tools/verify-module-highlighting.py` and `python tools/verify-page-navigation.py` against the preview. Check the card examples and the installation dependencies with both switches.

## What belongs under Home

The Home landing page keeps **Highlights & benchmarks**, **How it works** and **IntelliJ plugin**. Their anchors are `highlights`, `how-it-works` and `intellij-plugin`. Only **Highlights & benchmarks** appears as a section link in the menu. The other two sections remain accessible on the page and by direct URL. The plugin widget accompanies the introduction. Marc Magon’s Gravatar lives below **Built On** in navigation.

App Builder is a top-level link between Home and Releases. It opens `/builder` with its project preview. The Home branch contains Highlights & benchmarks and the individual guides. The REST services submenu lists First request, Orders API, Order retries, REST extensions, REST client and Browser access (CORS). First request retains `/platform/rest-services`. The other five guides have their own URLs. Old section bookmarks follow their headings to the new guides.

Each guide builds its desktop aside and mobile index from its own headings. Keep code panels open by default with `sourceExample` and `codeBlockWithTitle`. The extension cards retain their Java and Kotlin dialogs.

| Reader intent | Entries in menu order |
| --- | --- |
| Get oriented | AI skills → Code examples → For developers → Foundations → Modular design |
| Find a dependency | Module categories → Full module catalog → Full services catalog |
| Build a service | Configuration → REST services → Security |
| Run and observe it | Vert.x deployment → MicroProfile → Telemetry |
| Package and operate it | JLink deployment → Native Image deployment → WebAssembly deployment → Cloud-aware logging |

[PlatformTopic.java](../src/main/java/com/guicedee/website/pages/PlatformTopic.java) supplies the order, labels, page factories and old anchors. It reads each route from the page’s `@NgRoutable`. [HomePage.java](../src/main/java/com/guicedee/website/pages/HomePage.java) owns the introduction and carousel. Keep the two catalogs distinct from the top-level Modules and Services branches.

## App Builder templates

Keep **Include templates** directly below **Include APM skills** and off by default. Both Browse Project and Download ZIP call `createProjectZip()`. Resolve the current language, package, modules and stacks at that point. Standard starters go into `src/main`. The separate `templates/` tree holds alternative implementations, optional hooks and package annotations that require configuration. Keep Java package annotations in Java for Kotlin projects. Dependencies without IntelliJ file templates are listed in `TEMPLATES.md`.

[Refresh the catalog](../tools/refresh-builder-templates.py) from the pinned commit in the sibling IntelliJ plugin checkout. Run `python tools/refresh-builder-templates.py` and review the generated `src/main/resources/builder-templates.json`. When updating the pin, check the API adaptations, Java-only fallbacks and the Apache license. Keep one output path per starter and verify the Guice provider declaration in the project descriptor.

Run `python tools/verify-builder-templates.py` against the local site for every selector and preset in both languages, including preview, ZIP, opt-out, package changes and the Maven and Gradle variants. The test saves representative projects under `target/template-downloads`. Check compilation separately when updating the plugin snapshot.

## Code examples

The [Code examples page](../src/main/java/com/guicedee/website/pages/CodeExamplesPage.java) uses a searchable list in the right aside at 1100 px and above. On smaller screens the same list opens above the selected project. Group projects by category in `wa-details` with matching project counts. Open only the selected category, or the first matching category if search hides the selection. Keep the project title, Browse Project button, bounded code viewer, build commands and Home footer in the main column. A project link such as `/platform/code-examples?example=Kafka%2FBasic` must reopen the project on reload.

Use the shared `ProjectFilesDialog` from App Builder and Getting Started. Browse Project opens the same archive as Download ZIP. Use the header language for the four quick examples. For repository files, show the actual language. Switch to the matching project when both Java and Kotlin versions exist. Keep the repository's Maven commands independent of the build tool selected for new applications.

Run `python tools/refresh-example-projects.py <full-commit-sha>` to update the pinned Examples revision. Without an argument it rebuilds the current manifest. The generator reads a GitHub REST archive in memory and writes only `src/main/resources/example-index.json`. Review the primary paths, supporting modules and descriptions. The site reads individual files from GitHub Raw at that revision. Browse Project and Download ZIP assemble the same standalone project in memory, including the wrapper, selected Maven parents and dependencies. The 2.7.0 downloads supply missing Jakarta module reads for Auth and CDI and run Kotlin compilation in-process.

After rebuilding, run `python tools/verify-code-examples.py --all-downloads` against the local preview. Use `--compile` with JDK 25 to also compile each download in a separate temporary directory with its own wrapper. Both checks require access to GitHub Raw.


## Build a recognisable page

| Element | Pattern |
| --- | --- |
| Page introduction | Use `platformPage(...)` for Home guides. The filled banner contains one topic H1, a short outcome-focused H2 and a brief introduction. The brand tint and bottom rule separate the introduction from the first task. |
| Title icon | Choose one Sharp Duotone icon from the Font Awesome Pro catalogue in `PlatformTopic`. Match the reader’s task, such as sliders for Configuration. `homeHeading` places it before the H1 and hides it from screen readers. Keep the title meaningful on its own. Check the longest title at 320 px and in both themes. Leave App Builder’s workspace header-free. |
| Information callout | Keep the action and any required conditions in the paragraph. Move a useful exception or troubleshooting hint into one short `infoNote(...)` beside the example. For instance, “An explicit `HTTP_HOST` overrides the annotation.” Remove the sentence from the paragraph. The small brand callout includes a decorative info icon and visible Markdown text, so touch and keyboard users get the same tip. Use a labelled disclosure for longer explanations. |
| Section breaks | For landing-page sections use `buildSection(...)` with a short eyebrow label, title and supporting line. For guide sections put an H2 in the content stack. Its thin rule, short brand accent and soft glow travel with the heading when search scrolls to it. Use H3 for a step within that section. |
| Body | Keep paragraphs short, with the shared reading width and line height. Use the public, invitational tone of the developer guide. Explain a benefit with an example. GuicedEE runs on Guice and Vert.x. Explain CDI as optional migration or portability support and introduce MicroProfile only where relevant. |
| Cards | Group comparable choices in a responsive grid. Use a meaningful title, a short purpose and a separate note for coordinates or defaults. Stack cards on narrow screens. Let long names wrap and remain copyable. |
| Examples | Use `CodeSample` and the Web Awesome code highlighter. Use `sourceExample` for Java/Kotlin pairs and `mavenGradleCodeBlock` for build files. Switch application sources and filenames with the header language. Use `moduleExample` for descriptors so Kotlin adds `requires com.guicedee.kotlin;`. Keep `module-info.java` and `package-info.java` in Java. Include `com.guicedee:kotlin` in Kotlin dependency examples for both Maven and Gradle. Use a language-appropriate grammar for shell commands, properties and XML. |
| Code previews | Use the shared `wa-code-highlighter` rule in `code.css`. It sets preview text to `--wa-font-size-2xs` on desktop and mobile. This rule applies only to previews. |
| Inline code | Use backticks in `richText` or `inlineCode(value)` inside `bodyTextHtml`. Mark annotations, methods, paths, environment keys, defaults and Maven coordinates consistently, including card notes. Examples include `@TelemetryOptions`, `BENCH_UPSTREAM` and `com.guicedee.services:commercetools`. Show loopback URLs as code so visitors do not follow a link to their own machine. |
| Details | `pageDetails` opens examples by default on Home and `platform/` guides. For long catalogs with many choices, start each `wa-details` closed using `pageDetails(...).setOpen(false)`. Both full catalogs follow this pattern. Give each summary a searchable name and include collapsed content in filtering. Keep the optional CDI bridge last in the module catalog. Check the initial page length on desktop and phone. |
| Footer | Use `platformFooter` for previous, Home and next links in reading order. The final guide leads to Getting Started. The landing page links to the categories, both catalogs and the first guide. |

Use [WebsitePage.java](../src/main/java/com/guicedee/website/pages/WebsitePage.java) for shared helpers. The [layout styles](../src/main/resources/src/assets/layout.css) define the banner, section rules, heading levels and reading width. The guide H2 selectors expect a direct content stack or one nested stack. Check the rendered result after adding wrappers. Reuse [feature styles](../src/main/resources/src/assets/features.css) for cards, inline code and footers, [code styles](../src/main/resources/src/assets/code.css) for examples and [component styles](../src/main/resources/src/assets/components.css) for the site shell.

### Highlight module descriptors

Give `module-info.java` its own block, separate from XML dependencies and application sources. Indent directives by four spaces and continuation lines by another four. Use `moduleExample(title, descriptor)` for a descriptor with dependencies. For a standalone service directive without a dependency list, use `codeBlock(source, "jpms")`.

The guides, Code Examples and project browser share [the JPMS grammar](../src/main/resources/src/assets/project-grammars.js) through `app.moduleLanguage()`. Web Awesome colours directives such as `requires` and `opens` separately from module and package names. Java is the fallback during loading and the language for Markdown exports. Keep the shared theme colours in both language modes. The same registry highlights Azure Bicep in the project viewer without modifying the downloaded template.

Run `python tools/verify-module-highlighting.py --url http://localhost:4200` against the generated site. Add new guide routes and descriptor counts to the check. It verifies keyword and name highlighting while switching between Java and Kotlin.

### Format Dockerfiles

Use the Web Awesome `dockerfile` grammar for standalone samples and the extensionless `Dockerfile` in Browse Project. Separate stages and runtime settings with blank lines. Wrap long build commands with a trailing backslash and four spaces of continuation indentation. Generate this layout in [the deployment template](../src/main/resources/deployment/generate.ts) so the preview, clipboard and ZIP agree.

Keep the JDK and build tools in build stages. Use a non-root distroless Java 25 runtime for JVM projects and the distroless C/C++ runtime for native executables. Keep the exec-form entrypoint last. Run `node tools/verify-deployment-builder.cjs` against a fresh build to check the preview, highlighting and generated files.

## Keep navigation predictable

- Build both the desktop menu and mobile drawer from [SiteNavigation.java](../src/main/java/com/guicedee/website/SiteNavigation.java). Keep every page and subgroup expanded, without collapse controls. Show indentation guides at each level. A platform route marks its child page current. On a page with section links, the highlight follows the section in view, including the last section at the bottom.
- [WebsiteBoot.java](../src/main/java/com/guicedee/website/WebsiteBoot.java) keeps search above the vertical `wa-scroller`. The tree, Support, Built On and profile scroll together. Keep keyboard focus and the last link visible. Use matching headings and brand dividers for Built on and About the Author. The article scrolls independently. Inside Home’s carousel, wheel scrolling continues onto the page at the end of a slide.
- Retain the hosted Web Awesome kit, dark surfaces and brand tokens. The Java/Kotlin and Maven/Gradle switches have a vertical brand divider, blue off states and brand on states. Scope those styles to those switches. The selections persist independently and carry into App Builder. Java and Gradle are the defaults.
- Preserve old bookmarks. For example, `/home#zero-file-based-config-philosophy` leads to `/platform/configuration` and `/capabilities#full-module-catalog` leads to `/platform/full-module-catalog`. Test direct loads, repeated clicks, search hits, reload and browser history. Keep the target visible below the header.

## When another navigation category is ready

Audit cards as well as page sections. Record which open examples, which already link to documentation and which only report results. Reuse the [shared example dialog](styling.md) and both header preferences. Include the new category in browser checks for all four combinations before treating it as a reference for the next group.

1. List its existing headings, fragments, search targets and filters. Map each to a retained section, a new route, or a link to an existing guide. Give every moved item a destination before removing it.
2. Establish reading order and parent ownership. The current `PlatformTopic`, footer and [navigation methods](../src/main/resources/site-navigation-methods.ts) assume Home for `platform/`. Generalise that mapping for another branch before reusing the layout. Keep related guides together in the original category.
3. Build pages from the Java sources. Update navigation, old fragment redirects, search and page metadata together. [SiteSearchIndex.java](../src/main/java/com/guicedee/website/SiteSearchIndex.java) and [SiteDiscovery.java](../src/main/java/com/guicedee/website/SiteDiscovery.java) supply search, Markdown and the sitemap. Check the separate route lists in [crawler generation](../tools/sync-crawler-docs.py) and [nginx](../src/main/nginx/site.conf). Generated files under `target/` are build output.
4. Review one converted category on desktop and mobile before repeating it. Check 320 px wrapping, long coordinates, keyboard navigation, search results, old URLs, footer order, filters, both languages and both build tools. Confirm the page still makes sense when opened directly.
5. Update expected routes and section counts in [navigation checks](../tools/verify-page-navigation.py) as part of the split. Use [scroll checks](../tools/verify-scroll-behavior.py), [search checks](../tools/verify-site-search.cjs) and [discovery checks](../tools/verify-site-discovery.py) for their respective behaviours. Record what was actually tested and any remaining long pages.
