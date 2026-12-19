package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.components.NgIf;
import com.jwebmp.core.base.angular.components.NgFor;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.webawesome.components.codehighlighter.WaCodeHighlighter;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.checkbox.WaCheckbox;
import com.jwebmp.webawesome.components.dialog.WaDialog;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.markdown.WaMarkdown;

/** Shared project browser. Each page supplies its own file paths and lazy source readers. */
final class ProjectFilesDialog extends WaDialog<ProjectFilesDialog> {
    static final String CLEANUP = "Object.values(this.previewWorkers).forEach(worker => worker?.terminate());";

    static String previewFields() {
        return """
                filePreviewOpen = false;
                previewFiles: Array<{path: string, name: string, depth: number, directory: boolean}> = [];
                previewSelected = '';
                previewContent = '';
                previewZip!: JSZip;
                previewName = '';
                private previewWorkers: Partial<Record<'java' | 'kotlin', Worker>> = {};
                private previewRequest = 0;
                previewSource = '';
                previewFormat = '';
                previewOriginal = false;
                previewWrap = true;
                previewMarkdown = false;
                previewPom = '';
                snapshotsEnabled = false;
                """;
    }

    static String previewMethods() {
        return """
                async saveProjectZip(zip: JSZip, base: string) {
                    const blob = await zip.generateAsync({type: 'blob', platform: 'UNIX'});
                    const url = URL.createObjectURL(blob);
                    const a = document.createElement('a');
                    a.href = url;
                    a.download = base + '.zip';
                    a.click();
                    URL.revokeObjectURL(url);
                }
                enableSnapshots(enabled: boolean) {
                    this.snapshotsEnabled = enabled;
                    const path = this.previewName + '/pom.xml';
                    const repository = this.app.mavenSnapshots.replace(/^/gm, '    ');
                    let pom = this.previewPom;
                    if (enabled && !pom.includes(this.app.snapshotRepo)) {
                        pom = pom.replace('</project>', repository + '\\n</project>');
                    } else if (!enabled) {
                        // The header may have already added this repository to the generated POM.
                        pom = pom.replace(/<repository>\\s*<id>guicednet-snapshots<\\/id>[^]*?<\\/repository>/, '')
                            .replace(/<repositories>\\s*<\\/repositories>/, '');
                    }
                    this.previewZip.file(path, pom, {createFolders: false});
                    if (this.previewSelected === path) this.selectPreviewFile(path);
                }
                async openProjectFiles(zip: JSZip, name: string, signal?: AbortSignal) {
                    this.previewZip = zip;
                    this.previewName = name;
                    const base = name + '/';
                    // Show one project-relative folder label per directory containing files.
                    const folders = new Map<string, string[]>();
                    const launchers = new Set(['mvn', 'mvn.cmd', 'mvnw', 'mvnw.cmd', 'gradle', 'gradle.bat', 'gradle.cmd', 'gradlew', 'gradlew.bat', 'gradlew.cmd']);
                    for (const [path, entry] of Object.entries(zip.files)) {
                        if (entry.dir || !path.startsWith(base)) continue;
                        const relative = path.slice(base.length);
                        const split = relative.lastIndexOf('/') + 1;
                        const filename = relative.slice(split);
                        if (launchers.has(filename)) continue;
                        const folder = relative.slice(0, split);
                        if (!folders.has(folder)) folders.set(folder, []);
                        folders.get(folder)!.push(filename);
                    }
                    const build = zip.file(base + 'build.gradle.kts') ? 'build.gradle.kts' : 'pom.xml';
                    const priority = (name: string) => name === build ? 0 : name === 'MODULES.md' ? 1 : 2;
                    this.previewFiles = [];
                    for (const folder of [...folders.keys()].sort()) {
                        if (folder) this.previewFiles.push({
                            path: base + folder, name: folder.slice(0, -1), depth: 0, directory: true
                        });
                        const names = folders.get(folder)!;
                        names.sort((a, b) => priority(a) - priority(b) || a.localeCompare(b));
                        for (const name of names) this.previewFiles.push({
                            path: base + folder + name, name, depth: folder ? 1 : 0, directory: false
                        });
                    }
                    this.snapshotsEnabled = false;
                    this.previewPom = '';
                    await this.selectPreviewFile(base + build);
                    if (build === 'pom.xml' && !signal?.aborted) {
                        this.previewPom = this.previewSource;
                        this.snapshotsEnabled = this.app.snapshot();
                        if (this.snapshotsEnabled && !this.previewPom.includes(this.app.snapshotRepo)) {
                            this.enableSnapshots(true);
                        }
                    }
                    if (!signal?.aborted) this.filePreviewOpen = true;
                }
                revealPreviewFile() {
                    const dialog = document.querySelector('.project-files-dialog');
                    dialog?.querySelector('.builder-file-tree')?.scrollTo(0, 0);
                    dialog?.querySelector('wa-code-highlighter')?.scrollTo(0, 0);
                }
                async selectPreviewFile(path: string) {
                    const file = this.previewZip.file(path);
                    if (!file) return;
                    const id = ++this.previewRequest;
                    this.previewSelected = path;
                    this.previewMarkdown = this.previewLanguage(path) === 'markdown';
                    this.previewOriginal = false;
                    this.previewFormat = '';
                    this.previewSource = '';
                    this.previewContent = '';
                    const content = await file.async('string');
                    if (id !== this.previewRequest) return;
                    this.previewSource = content;
                    this.previewContent = content;
                    if (this.previewLanguage(path) === 'markdown') {
                        // Angular strips script tags from templates. Web Awesome reads this inert text node.
                        await customElements.whenDefined('wa-markdown');
                        if (id !== this.previewRequest) return;
                        const viewer = document.querySelector('.project-files-dialog wa-markdown');
                        // Zone.js can clear Web Awesome's slot-change guard before its own output
                        // triggers another render. Only a new source should trigger the slot handler.
                        viewer?.shadowRoot?.addEventListener('slotchange', this.guardMarkdownOutput, true);
                        const source = document.createElement('script');
                        source.type = 'text/markdown';
                        source.textContent = content;
                        viewer?.replaceChildren(source);
                        viewer?.scrollTo(0, 0);
                    }
                    if (this.previewFormatter()) this.formatPreview(id, content);
                    document.querySelector('.project-files-dialog wa-code-highlighter')?.scrollTo(0, 0);
                }
                private guardMarkdownOutput(event: Event) {
                    const host = (event.currentTarget as ShadowRoot).host;
                    if (host.childNodes.length > 1) event.stopPropagation();
                }
                showOriginalPreview() {
                    ++this.previewRequest;
                    this.previewOriginal = true;
                    this.previewContent = this.previewSource;
                    this.previewFormat = 'Original source';
                }
                reformatPreview() {
                    this.previewOriginal = false;
                    this.formatPreview(++this.previewRequest, this.previewSource);
                }
                previewFormatter(): 'java' | 'kotlin' | undefined {
                    if (this.previewSelected.endsWith('.java')) return 'java';
                    if (this.previewSelected.endsWith('.kt') || this.previewSelected.endsWith('.kts')) return 'kotlin';
                    return undefined;
                }
                private formatPreview(id: number, source: string) {
                    const language = this.previewFormatter();
                    if (!language) return;
                    this.previewFormat = language === 'java' ? 'Formatting Java…' : 'Formatting Kotlin…';
                    try {
                        if (!this.previewWorkers[language]) {
                            const worker = language === 'java'
                                ? new Worker('/java-formatter/worker.js')
                                : new Worker('/kotlin-formatter/worker.js', {type: 'module'});
                            this.previewWorkers[language] = worker;
                            worker.onmessage = ({data}) => {
                                if (data.id !== this.previewRequest) return;
                                this.previewContent = data.code || this.previewSource;
                                const ms = data.elapsed < 1 ? '<1' : Math.round(data.elapsed);
                                this.previewFormat = data.code
                                    ? 'Formatted in ' + ms + ' ms in WebAssembly'
                                    : 'Formatting unavailable · Original source';
                            };
                            worker.onerror = () => {
                                if (this.previewWorkers[language] !== worker) return;
                                worker.terminate();
                                delete this.previewWorkers[language];
                                if (this.previewFormatter() === language && this.previewFormat.startsWith('Formatting')) {
                                    this.previewFormat = 'Formatting unavailable · Original source';
                                }
                            };
                        }
                        this.previewWorkers[language].postMessage({id, source});
                    } catch {
                        this.previewFormat = 'Original source';
                    }
                }
                previewLanguage(path: string): string {
                    if (path.endsWith('/module-info.java')) return this.app.moduleLanguage();
                    if (path.split('/').pop() === 'Dockerfile') return 'dockerfile';
                    const extension = path.split('/').pop()?.split('.').pop() || '';
                    const grammars: Record<string, string> = {
                        java: 'java', kt: 'kotlin', kts: 'kotlin', xml: 'html', json: 'json', bicep: 'bicep',
                        md: 'markdown', markdown: 'markdown', yml: 'yaml', yaml: 'yaml', properties: 'ini', example: 'ini', mvnw: 'bash'
                    };
                    return grammars[extension.toLowerCase()] || '';
                }
                previewIcon(name: string): string {
                    if (name === 'Dockerfile') return 'box';
                    if (name === 'module-info.java') return 'cubes';
                    if (name.endsWith('.gradle.kts')) return 'gears';
                    if (name.startsWith('mvnw')) return 'terminal';
                    const icons: Record<string, string> = {
                        java: 'mug-hot', kt: 'code', kts: 'code', xml: 'file-code',
                        md: 'book-open', json: 'brackets-curly', bicep: 'cloud', yml: 'sliders', yaml: 'sliders',
                        properties: 'sliders', example: 'sliders', sh: 'terminal', cmd: 'terminal'
                    };
                    return icons[name.split('.').pop() || ''] || 'file-lines';
                }
                """;
    }

    ProjectFilesDialog(String id, String subtitle) {
        super(id);
        addClass("home-dialog project-files-dialog");
        setLabel("Project files");
        addAttribute("(wa-after-show)", "revealPreviewFile()");
        var filesTitle = new DivSimple<>();
        filesTitle.addAttribute("slot", "label");
        filesTitle.setText("Project files");
        var summary = new DivSimple<>();
        summary.addClass("builder-file-summary");
        summary.setText(subtitle);
        filesTitle.add(summary);
        add(filesTitle);
        setLightDismiss(true);
        setScrolling(true);
        addAttribute("[open]", "filePreviewOpen");
        addAttribute("(wa-after-hide)", "filePreviewOpen = false");
        addStyle("--width", "min(94vw, 76rem)");
        var browser = new DivSimple<>();
        browser.addClass("builder-file-browser");
        var tree = new DivSimple<>();
        tree.addClass("builder-file-tree");
        tree.addAttribute("aria-label", "Project files");
        var rows = new NgFor<>("file", "previewFiles", "file.path");
        var folder = new NgIf("file.directory");
        var label = new DivSimple<>();
        label.addClass("builder-folder-label");
        label.addAttribute("[attr.title]", "file.name");
        label.setText("📁 {{ file.name }}");
        folder.add(label);
        rows.add(folder);
        var fileOnly = new NgIf("!file.directory");
        var row = new WaButton<>();
        row.setVariant(Variant.Neutral);
        row.setAppearance(Appearance.Plain);
        row.setSize(com.jwebmp.webawesome.components.Size.Small);
        row.addClass("builder-file-row");
        row.addAttribute("[style.padding-inline-start.px]", "file.depth * 10");
        row.addAttribute("[attr.title]", "file.path");
        row.addAttribute("[attr.aria-current]", "previewSelected === file.path ? 'true' : null");
        row.addAttribute("(click)", "selectPreviewFile(file.path)");
        var icon = new WaIcon<>();
        icon.addAttribute("slot", "start");
        icon.addAttribute("aria-hidden", "true");
        icon.addAttribute("[name]", "previewIcon(file.name)");
        icon.addAttribute("[attr.data-file-icon]", "previewIcon(file.name)");
        row.add(icon);
        row.setText("{{ file.name }}");
        fileOnly.add(row);
        rows.add(fileOnly);
        tree.add(rows);
        browser.add(tree);
        var fileView = new DivSimple<>();
        fileView.addClass("builder-file-content");
        var toolbar = new DivSimple<>();
        toolbar.addClass("builder-file-tools");
        toolbar.addAttribute("role", "group");
        toolbar.addAttribute("aria-label", "Preview formatting");
        var markdownTools = new NgIf("previewLanguage(previewSelected) === 'markdown'");
        for (var mode : new String[]{"Preview", "Source"}) {
            var button = new WaButton<>(mode, Variant.Neutral);
            button.setSize(com.jwebmp.webawesome.components.Size.Small);
            boolean rendered = mode.equals("Preview");
            button.addAttribute("[attr.aria-pressed]", rendered ? "previewMarkdown" : "!previewMarkdown");
            button.addAttribute("(click)", "previewMarkdown = " + rendered);
            markdownTools.add(button);
        }
        toolbar.add(markdownTools);
        var formatTools = new NgIf("previewFormatter()");
        var original = new WaButton<>("Original", Variant.Neutral);
        original.addAttribute("[attr.aria-pressed]", "previewOriginal");
        original.setSize(com.jwebmp.webawesome.components.Size.Small);
        original.addAttribute("(click)", "showOriginalPreview()");
        original.addAttribute("[disabled]", "!previewSource");
        formatTools.add(original);
        var format = new WaButton<>("Format", Variant.Neutral);
        format.addAttribute("[attr.aria-pressed]", "!previewOriginal");
        format.setSize(com.jwebmp.webawesome.components.Size.Small);
        format.addAttribute("[attr.title]", "previewFormatter() === 'kotlin' ? 'Run Scalar Kotlin Format in WebAssembly' : 'Run Open Java Format in WebAssembly'");
        format.addAttribute("(click)", "reformatPreview()");
        format.addAttribute("[disabled]", "!previewSource");
        formatTools.add(format);
        toolbar.add(formatTools);
        var wrap = new WaCheckbox<>();
        wrap.setText("Wrap lines");
        wrap.addAttribute("[checked]", "previewWrap");
        wrap.addAttribute("(checkedChange)", "previewWrap = $event");
        var sourceTools = new NgIf("!previewMarkdown");
        sourceTools.add(wrap);
        toolbar.add(sourceTools);
        var status = new DivSimple<>();
        status.addClass("builder-format-status");
        status.addAttribute("role", "status");
        status.setText("{{ previewFormat }}");
        toolbar.add(status);
        fileView.add(toolbar);
        // Recreate the highlighter on mode changes even when formatting leaves the text identical.
        for (boolean raw : new boolean[]{false, true}) {
            var code = new WaCodeHighlighter<>();
            code.bindCode("previewContent");
            code.addAttribute("[language]", "previewLanguage(previewSelected)");
            code.setWithoutDedent(true);
            code.addAttribute("[wrap]", "previewWrap");
            if (raw) code.addAttribute("data-original", "true");
            var sourceView = new NgIf(raw ? "!previewMarkdown && previewOriginal" : "!previewMarkdown && !previewOriginal");
            sourceView.add(code);
            fileView.add(sourceView);
        }
        var markdown = new WaMarkdown<>();
        markdown.addAttribute("[style.display]", "previewMarkdown ? 'block' : 'none'");
        fileView.add(markdown);
        browser.add(fileView);
        add(browser);

        var snapshots = new WaCheckbox<>();
        snapshots.addAttribute("slot", "footer");
        snapshots.addStyle("align-self", "center");
        snapshots.addAttribute("[hidden]", "!previewPom");
        snapshots.setText("Enable snapshots from guiced.net");
        snapshots.addAttribute("[checked]", "snapshotsEnabled");
        snapshots.addAttribute("(checkedChange)", "enableSnapshots($event)");
        add(snapshots);
        var download = new WaButton<>("Download ZIP", Variant.Brand);
        download.addAttribute("slot", "footer");
        download.addAttribute("(click)", "saveProjectZip(previewZip, previewName)");
        var iconDownload = new WaIcon<>("download");
        iconDownload.addAttribute("slot", "start");
        iconDownload.addAttribute("aria-hidden", "true");
        download.add(iconDownload);
        add(download);
    }
}
