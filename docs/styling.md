# Card and dialog styling

Use [Home](home-navigation.md) as the reference for another navigation group. Start with the reader’s next action. A feature that needs a usage example gets a dialog. A module with a documentation viewer opens that viewer. A status summary can stay informational. Keep existing links and controls independent of the card click.

## Build the card in Java

Use [WebsitePage](../src/main/java/com/guicedee/website/pages/WebsitePage.java) to create the card. The fourth argument explains where to use the example and what result to expect. The fifth supplies the code, its label and its syntax highlighting together.

```java
grid.add(usageCard("List orders", "Return the current orders.", null,
        "Request GET /orders and check the returned list.",
        sourceUsage("@GET @Path(\"/orders\")\npublic List<Order> list() { return orders.all(); }",
                    "@GET @Path(\"/orders\")\nfun list(): List<Order> = orders.all()")));
```

Use `usageCardHtml` for formatted body text and `withUsage` to attach the same controls to a custom card. Give each dialog a unique title on its page. The helper derives the trigger target from that title.

## Follow the header preferences

Use the existing `app.useKotlin()` and `app.useGradle()` signals. Java and Gradle are the defaults. The two choices persist independently. A Kotlin Gradle script can build a Java application.

| Content | Helper | What changes |
| --- | --- | --- |
| Application method, class or annotation | `sourceUsage(java, kotlin)` | The language switch changes the source, label and grammar. Supply real examples for both languages. |
| Dependencies and BOMs | `buildUsage(maven, gradle, kotlinMaven, kotlinGradle)` | The build switch chooses XML or Kotlin DSL. The language switch chooses the dependencies for that application. |
| Module descriptor with dependencies | `moduleUsage(descriptor)` | Start from the Java descriptor. Kotlin adds `requires com.guicedee.kotlin;` before the first requires directive. Both use JPMS highlighting. |
| Standalone provider directive | `fixedUsage(sample, "jpms")` | Both modes keep the provider declaration in `module-info.java`. |
| Package annotation | `fixedUsage(sample, "package")` | Both languages use Java syntax in `package-info.java`. |
| Commands, environment settings, container files | `fixedUsage` with `bash`, `properties` or `dockerfile` | Keep the format and label when the command or setting is shared. |

Keep explanations accurate for every selection. For example, say “Add the REST dependency” when the dialog can display either build tool. Use the actual filename for downloaded or published files. The project browser mirrors the selected archive, including its Maven wrapper.

## Keep dialogs consistent

Reuse [features.css](../src/main/resources/src/assets/features.css). The `home-dialog` class supplies the brand accent, softly shaded header, close control and backdrop. Use it on existing viewers while preserving their own dimensions and actions. The `usage-dialog` class gives short examples a bounded reading width and a separate `usage-sample` panel. Keep the `usage-language` row and the highlighter’s copy control visible without hover. Use the shared [11px code size](../src/main/resources/src/assets/code.css) for previews, dialogs and file viewers.

Use the native **View example** button for keyboard access. The card forwards background clicks to it. Escape should return focus to that button. Keep code selectable, preserve line breaks in the copied source and allow long names to wrap at 320 px.

## Chapters and long reference lists

Use `brandCode` inside HTML card copy for annotations, method calls, artifact names, configuration keys, environment variables, paths and literal status values. Give long environment names natural break points after underscores. Keep the plain title for the dialog and search anchor. See `cloudCard` in [CloudPage.java](../src/main/java/com/guicedee/website/pages/CloudPage.java) for a card that pairs a usage example with build dependencies.

Open every `wa-details` code viewer by default in End-to-End Guide, Capabilities and Modules, including the Maven-only runtime example. Keep the End-to-End module groups collapsed until selected. Check the expanded layout on a phone. In Cloud, keep the long readiness response optional.

For repeated card titles such as “Environment-driven”, use the shared `withUsage` helper. It gives each dialog a unique target. Keep copy buttons and links independent of the card click. In Capabilities, use `dependencyUsage` for BOM-managed coordinates, `sourceUsage` for bilingual code and `commandUsage` for build-specific shell commands. Keep package descriptors, environment settings and platform commands in their native format.

Match the REST guide within each chapter. Give each step one direct task heading (`h2`), a normal medium-size Markdown paragraph and its example or disclosure. Use the large stack gap between them. The heading supplies the accent rule. Omit the uppercase label and muted subtitle, and use the heading text in the aside. Preserve existing section IDs and heading search anchors when rewriting titles.

Follow the [End-to-End chapter pattern](home-navigation.md#long-guides-with-nested-menus) for a long walkthrough. Reuse the Home banner, heading rules, footer and mobile index. Avoid stacking the legacy section glow behind the Home heading accent. Keep the main chapter and the active aside in sync when a fragment opens a different chapter.

Group long module lists under short disclosure labels. A filter should expose matches inside closed groups. Keep the whole card clickable for documentation and leave the separate example link usable. Prefer another menu level when a reader would otherwise have to scroll past unrelated branches.

## Verify the next navigation group

Extend [the browser checks](../tools/verify-home-cards.py) with the new routes and representative source and dependency cards. Select the preferences in the header, open the dialog, close it, change one switch and reopen the same card. Check the label, grammar, visible source and copied text.

| Application | Maven · pom.xml | Gradle · build.gradle.kts |
| --- | --- | --- |
| Java | XML dependencies without the Kotlin module | Kotlin DSL without the Kotlin module |
| Kotlin | XML including the Kotlin module | Kotlin DSL including the Kotlin module |

Run `python tools/verify-home-cards.py` and `python tools/verify-module-highlighting.py` against the production preview on port 4200. Check desktop and narrow phone widths, including a long setting name. Confirm existing project links, filters, bookmarks and keyboard navigation still work.
