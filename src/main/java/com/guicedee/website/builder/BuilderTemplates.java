package com.guicedee.website.builder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/** Pinned IntelliJ template sources. Regenerate with tools/refresh-builder-templates.py. */
public final class BuilderTemplates {
    private BuilderTemplates() {}

    public static String fields() {
        try (var input = BuilderTemplates.class.getResourceAsStream("/builder-templates.json")) {
            if (input == null) throw new IllegalStateException("Missing builder template catalog");
            return """
                    includeModuleTemplates = false;
                    includeAiTemplates = false;
                    private readonly starters: {
                        revision: string;
                        license: string;
                        groups: Record<string, string[]>;
                        optional: string[];
                        templates: Record<string, Record<string, {file: string, path: string, source: string}>>;
                    } = """ + new String(input.readAllBytes(), StandardCharsets.UTF_8).trim() + ";";
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String methods() {
        return """
                private templateKeys() {
                    const keys = new Set(this.starters.groups['*']);
                    for (const name of this.selectedModules) {
                        for (const key of this.starters.groups[name] ?? []) keys.add(key);
                    }
                    if (keys.has('PersistenceModule') && keys.has('RestService')) {
                        for (const key of this.starters.groups['REST + persistence']) keys.add(key);
                    }
                    return [...keys];
                }

                private templateFor(key: string) {
                    const versions = this.starters.templates[key];
                    return (this.isKotlin() && versions['kt']) || versions['java'];
                }

                templateSummary() {
                    const keys = this.templateKeys();
                    const optional = keys.filter(key => this.starters.optional.includes(key)).length;
                    const parts: string[] = [];
                    if (this.includeModuleTemplates) parts.push((keys.length - optional) + ' in src/main/');
                    if (this.includeAiTemplates) parts.push(optional + ' AI examples in templates/');
                    return parts.join(' · ');
                }

                private templateModuleInfo() {
                    const lines = ['    provides com.guicedee.client.services.lifecycle.IGuiceModule with ' + this.packageName + '.AppModule;'];
                    if (this.selectedModules.includes('REST Services')) {
                        lines.push('    opens ' + this.packageName + '.services to com.google.guice;');
                    }
                    return lines.join('\\n');
                }

                private templateLink(file: string) {
                    return 'https://github.com/GuicedEE/GuicedEEIntelliJPlugin/blob/' +
                        this.starters.revision + '/src/main/resources/fileTemplates/j2ee/' + file;
                }

                private addTemplates(zip: JSZip, base: string, pkgPath: string) {
                    const databases: Record<string, string> = {
                        'MySQL': 'mysql', 'PostgreSQL': 'postgresql', 'Oracle': 'oracle',
                        'DB2': 'db2', 'SQL Server': 'sqlserver'
                    };
                    const db = this.selectedModules.find(name => databases[name]);
                    const notes = ['# Project templates', ''];
                    if (this.includeModuleTemplates) {
                        notes.push('Review starter names and addresses in src/main/ before use.', '');
                    }
                    if (this.includeAiTemplates) {
                        notes.push('## AI assistant prompt', '',
                            'Use templates/ as reference examples. Adapt only the hooks and implementations needed for my request.',
                            'Check module-info.java for required providers, review endpoints and keep secrets out of source code.', '');
                    }
                    notes.push('## Template sources', '',
                        'Each link identifies the original IntelliJ template. Names and defaults have been adapted for this project.',
                        'See templates/LICENSE.txt for the plugin license.', '');
                    const libraries = this.selectedModules.filter(name => !this.starters.groups[name]);
                    if (libraries.length) {
                        notes.push('These selections have no dedicated IntelliJ file template and are included as dependencies: ' +
                            libraries.join(', ') + '.', '');
                    }
                    for (const key of this.templateKeys()) {
                        const optional = this.starters.optional.includes(key);
                        if (!(optional ? this.includeAiTemplates : this.includeModuleTemplates)) continue;
                        const entry = this.templateFor(key);
                        const root = optional ? 'templates/' : 'src/main/';
                        const lang = entry.path.endsWith('.kt') ? 'kotlin/' : 'java/';
                        const path = root + lang + entry.path.replace('__PACKAGE__', pkgPath);
                        const source = entry.source.replaceAll('__PACKAGE__', this.packageName)
                            .replaceAll('__MODULE__', this.artifactId.replace(/-/g, '.'))
                            .replaceAll('__DATABASE__', db ? databases[db] : 'postgresql');
                        zip.file(base + '/' + path, source);
                        notes.push('- [' + path + '](' + this.templateLink(entry.file) + ')');
                    }
                    zip.file(base + '/templates/LICENSE.txt', this.starters.license);
                    zip.file(base + '/TEMPLATES.md', notes.join('\\n') + '\\n');
                }
                """;
    }
}
