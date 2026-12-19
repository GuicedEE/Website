private async rawFile(path: string, signal: AbortSignal) {
    const encoded = path.split('/').map(encodeURIComponent).join('/');
    const response = await fetch('https://raw.githubusercontent.com/GuicedEE/Examples/' +
        this.catalog.revision + '/' + encoded, {signal});
    if (!response.ok) throw new Error('Cannot read ' + path);
    return response.arrayBuffer();
}

private limitModules(xml: string, modules: string[]) {
    // MCP is included explicitly when selected. Its optional profile also references JLink.
    const parent = xml.replace(/<profile>\s*<id>mcp-example<\/id>.*?<\/profile>/s, '');
    const entries = modules.map(m => '\n        <module>' + m + '</module>').join('');
    if (!parent.includes('<modules>')) throw new Error('Missing parent modules');
    return parent.replace(/<modules>.*?<\/modules>/s, entries ? '<modules>' + entries + '\n    </modules>' : '');
}

private standaloneFile(path: string, bytes: ArrayBuffer, modules: string[]) {
    const text = () => new TextDecoder().decode(bytes);
    if (path === 'pom.xml') return this.limitModules(text(), modules);
    if (modules.some(m => !m.includes('/') && path === m + '/pom.xml')) return this.limitModules(text(), []);
    if (path === '.mvn/maven.config' && modules.includes('Kotlin')) {
        // Keep compilation in-process so a standalone build needs no Kotlin daemon.
        return text() + '\n-Dkotlin.compiler.daemon=false\n';
    }
    // The published 2.7.0 examples relied on transitive Jakarta reads.
    if (path.endsWith('/src/main/java/module-info.java')) {
        const required = path.startsWith('Auth/') ? ['jakarta.annotation'] :
            path.startsWith('CDI/Basic/') ? ['jakarta.cdi', 'jakarta.inject', 'jakarta.interceptor'] : [];
        const source = text();
        const missing = required.filter(name => !source.includes('requires ' + name + ';'));
        if (missing.length) return source.replace('{', '{' + missing.map(name => '\n    requires ' + name + ';').join(''));
    }
    return bytes;
}

private async exampleZip(signal: AbortSignal) {
    const snapshot = this.app.snapshot();
    const project = this.selected;
    const base = this.archiveName.slice(0, -4) + '/';
    const url = this.projectUrl;
    const paths = [...this.catalog.shared];
    for (const module of project.modules) {
        if (!module.includes('/')) {
            paths.push(module + '/pom.xml');
        } else {
            const dependency = this.projects.find(p => p.path === module);
            if (!dependency) throw new Error('Missing example ' + module);
            paths.push(...dependency.files.map(file => module + '/' + file));
        }
    }
    const zip = new JSZip();
    await Promise.all(paths.map(async path => {
        const bytes = await this.rawFile(path, signal);
        const original = this.standaloneFile(path, bytes, project.modules);
        // Keep all parent and module versions consistent even if the user switches mid-download.
        const data = snapshot && path.endsWith('pom.xml')
            ? this.app.versioned(typeof original === 'string' ? original : new TextDecoder().decode(original), snapshot)
            : original;
        zip.file(base + path, data, {createFolders: false, unixPermissions: path === 'mvnw' ? 0o100755 : 0o100644});
    }));
    zip.file(base + 'README.md', '# GuicedEE ' + project.path + '\n\nWith JDK 25, run `' + this.buildCommand +
        '` from this folder. Use `mvnw.cmd` on Windows.\n\n[Original project](' + url +
        ')\n\nParent module lists have been limited to this example and its dependencies.\n', {createFolders: false});
    return zip;
}
