// Register against the same Web Awesome kit as the viewer, so both use one grammar registry.
export async function registerProjectGrammars() {
    const loader = document.querySelector('script[src$="/webawesome.loader.js"]');
    if (!loader) return false;
    const url = new URL('components/code-highlighter/grammars.js', loader.src);
    const { registerCodeGrammar } = await import(url.href);
    registerCodeGrammar('jpms', {
        scopeName: 'source.jpms',
        patterns: [
            { match: '//.*$', name: 'comment.line.jpms' },
            { begin: '/\\*', end: '\\*/', name: 'comment.block.jpms' },
            { match: '\\b(open|module|requires|transitive|static|exports|opens|to|uses|provides|with)\\b', name: 'keyword.control.jpms' },
            { match: '[A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*)*', name: 'entity.name.type.jpms' }
        ]
    });
    registerCodeGrammar('bicep', {
        scopeName: 'source.bicep',
        patterns: [
            { match: '//.*$', name: 'comment.line.bicep' },
            { begin: '/\\*', end: '\\*/', name: 'comment.block.bicep' },
            { begin: "'''", end: "'''", name: 'string.quoted.triple.bicep' },
            { match: "'(?:\\\\.|[^'\\\\])*'", name: 'string.quoted.single.bicep' },
            { match: '\\b[A-Za-z_]\\w*(?=\\s*:)', name: 'variable.other.property.bicep' },
            { match: '\\b(param|var|resource|module|output|targetScope|existing|type|func|metadata|import|from|as|if|for|in)\\b', name: 'keyword.control.bicep' },
            { match: '\\b(string|int|bool|array|object)\\b', name: 'entity.name.type.bicep' },
            { match: '\\b(true|false|null)\\b', name: 'constant.language.bicep' },
            { match: '\\b[0-9]+\\b', name: 'constant.numeric.bicep' },
            { match: '@?[A-Za-z_]\\w*(?=\\s*\\()', name: 'entity.name.function.bicep' }
        ]
    });
    return true;
}
