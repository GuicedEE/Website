private searchWords(value: string): string[] {
    return value.normalize('NFKD').replace(/\p{M}/gu, '').toLowerCase().match(/[\p{L}\p{N}]+/gu) || [];
}

updateSiteSearch(value: string) {
    const query = value.trim();
    const terms = this.searchWords(query).slice(0, 12);
    if (!terms.length) {
        this.searchResults = [];
        return;
    }
    const ranked = this.searchEntries.map(entry => {
        const title = this.searchWords(entry.title).join(' ');
        const text = this.searchWords(entry.page + ' ' + entry.title + ' ' + entry.text).join(' ');
        if (!terms.every(term => text.includes(term))) return null;
        const score = terms.reduce((sum, term) => sum + (title.includes(term) ? 8 : 1), 0)
            + (title === terms.join(' ') ? 20 : 0)
            + (text.includes(terms.join(' ')) ? 20 : 0);
        const preview = entry.text.replace(/\[([^\]]+)\]\([^)]+\)/g, '$1');
        const body = preview.toLowerCase();
        const phrasePosition = body.indexOf(query.toLowerCase());
        const longestTerm = [...terms].sort((a, b) => b.length - a.length)[0];
        const position = phrasePosition >= 0 ? phrasePosition : body.indexOf(longestTerm);
        const start = Math.max(0, position - (query.length > 24 ? 0 : 25));
        const excerpt = preview.slice(start, start + 150);
        return {...entry, score, snippet: (start ? '…' : '') + excerpt + (start + 150 < preview.length ? '…' : '')};
    }).filter((entry): entry is NonNullable<typeof entry> => entry !== null)
      .sort((a, b) => b.score - a.score || a.page.localeCompare(b.page) || a.title.localeCompare(b.title));
    this.searchResults = ranked.slice(0, 12);
}

selectSiteSearch(input: {value: string | null; inputValue: string}) {
    const result = this.searchResults.find(item => item.route + '#' + item.anchor === input.value);
    if (!result) return;
    input.value = null;
    input.inputValue = '';
    this.searchResults = [];
    void this.openSearchResult(result);
}

async openSearchResult(result: {route: string; anchor: string}) {
    const page = this.document.querySelector('wa-page') as any;
    if (page) page.navOpen = false;
    const tree = this.router.createUrlTree(['/' + result.route], {fragment: result.anchor});
    // A repeat selection of the current fragment still reveals the destination.
    const current = this.router.parseUrl(this.router.url);
    const currentRoute = (current.root.children['primary']?.segments || []).map(segment => segment.path).join('/');
    if (currentRoute === result.route && current.fragment === result.anchor) {
        await this.revealSearchFragment(this.router.url);
    } else {
        await this.router.navigateByUrl(tree);
        // NavigationEnd reveals the destination after the routed view renders.
    }
}

async revealSearchFragment(url: string) {
    const token = ++this.searchRevealToken;
    const parsed = this.router.parseUrl(url);
    const route = (parsed.root.children['primary']?.segments || []).map(segment => segment.path).join('/');
    const entry = this.searchEntries.find(item => item.route === route && item.anchor === parsed.fragment);
    const navigationSection = this.navigationAnchors[route]?.includes(parsed.fragment || '') ?? false;
    this.document.querySelectorAll('.site-search-target').forEach(element => element.classList.remove('site-search-target'));
    if (!entry && !navigationSection) return;
    // Wait for rendering, rather than delaying every link by a fixed interval.
    const nextFrame = () => new Promise<void>(resolve => requestAnimationFrame(() => resolve()));
    await nextFrame();
    const main = this.document.querySelector('wa-page > main');
    const filtered = main?.querySelector<HTMLElement>('.module-guide[data-filtering]');
    if (filtered) this.showModuleResults(filtered, '');
    if (main) this.selectGuideChapter(main);
    if (route === 'platform/code-examples') {
        this.document.querySelector('.example-workspace')?.dispatchEvent(
            new CustomEvent('reveal-example', {detail: parsed.fragment}));
    }
    let target: HTMLElement | null = null;
    for (let attempt = 0; attempt < 90; attempt++) {
        if (token !== this.searchRevealToken) return;
        target = this.document.getElementById(parsed.fragment!);
        if (target) break;
        await nextFrame();
    }
    if (!target || token !== this.searchRevealToken) return;
    await customElements.whenDefined('wa-page');
    const shell = this.document.querySelector('wa-page') as any;
    await shell?.updateComplete;
    if (token !== this.searchRevealToken) return;
    const drawer = shell?.shadowRoot?.querySelector('wa-drawer');
    if (drawer?.shadowRoot?.querySelector('dialog')?.open) {
        // Let the drawer restore focus before opening and focusing the destination.
        await new Promise<void>(resolve => {
            drawer.addEventListener('wa-after-hide', () => setTimeout(resolve, 0), {once: true});
            shell.navOpen = false;
        });
    }
    if (token !== this.searchRevealToken) return;
    // Section links and search results must remain reachable after filtering a page.
    const content = target.closest('.website-content');
    content?.querySelectorAll<HTMLElement>('[data-page-filter-hidden]').forEach(element => {
        element.style.display = '';
        element.removeAttribute('data-page-filter-hidden');
    });
    const pageFilter = content?.querySelector('.page-filter') as any;
    if (pageFilter) pageFilter.value = '';
    const ancestors: HTMLElement[] = [];
    const disclosures: HTMLElement[] = [];
    if (navigationSection && target.localName === 'wa-details') ancestors.push(target);
    for (let parent = target.parentElement; parent; parent = parent.parentElement) ancestors.unshift(parent);
    for (const ancestor of ancestors) {
        if (ancestor.localName === 'wa-details') {
            await customElements.whenDefined('wa-details');
            await (ancestor as any).updateComplete;
            if (token !== this.searchRevealToken) return;
            (ancestor as any).open = true;
            await (ancestor as any).updateComplete;
            const details = ancestor.shadowRoot?.querySelector('details');
            if (details) disclosures.push(details);
        }
        if (ancestor.localName === 'details') (ancestor as any).open = true;
        if (ancestor.localName === 'wa-tab-panel') {
            (ancestor.closest('wa-tab-group') as any)?.show(ancestor.getAttribute('name'));
        }
        if (ancestor.localName === 'wa-carousel-item') {
            const carousel = ancestor.closest('wa-carousel') as any;
            if (carousel) {
                await customElements.whenDefined('wa-carousel');
                await carousel.updateComplete;
                if (token !== this.searchRevealToken) return;
                const slides = Array.from(carousel.querySelectorAll(':scope > wa-carousel-item'));
                carousel.goToSlide(slides.indexOf(ancestor), 'instant');
            }
        }
    }
    // Only wait for disclosures that are actually animating. Plain section links
    // can scroll on the next frame; interrupted animations must not strand a reveal.
    await nextFrame();
    // On first load WaPage's ResizeObserver may not have published the header
    // height yet. Wait for that value, so direct links clear the fixed header.
    const header = shell?.querySelector(':scope > [slot="header"]');
    for (let attempt = 0; shell && header && attempt < 90; attempt++) {
        if (token !== this.searchRevealToken) return;
        const measured = parseFloat(getComputedStyle(shell).getPropertyValue('--header-height')) || 0;
        if (Math.abs(measured - header.getBoundingClientRect().height) < 2) break;
        await nextFrame();
    }
    const animations = disclosures.flatMap(element => element.getAnimations({subtree: true}))
        .filter(animation => animation.effect?.getTiming().iterations !== Infinity);
    if (animations.length) {
        await Promise.all(animations.map(animation => animation.finished.catch(() => undefined)));
        await nextFrame();
    }
    const slide = target.closest('wa-carousel-item');
    for (let attempt = 0; slide?.hasAttribute('inert') && attempt < 90; attempt++) {
        if (token !== this.searchRevealToken) return;
        // Carousel accessibility follows its intersection/scroll-end observers.
        await nextFrame();
    }
    if (token !== this.searchRevealToken || !target.isConnected) return;
    if (!navigationSection) target.classList.add('site-search-target');
    // A centred section title can leave the preceding branch at the scroll threshold.
    const guideHeading = this.isGuideHeading(target) || target.matches('.content-section h2[data-search-anchor]');
    if (guideHeading) {
        const header = this.document.querySelector('wa-page > [slot="header"]');
        target.style.scrollMarginTop = ((header?.getBoundingClientRect().bottom || 0) + 16) + 'px';
    }
    target.scrollIntoView({block: navigationSection || guideHeading ? 'start' : 'center', behavior: 'auto'});
    if (navigationSection && !target.hasAttribute('tabindex')) target.setAttribute('tabindex', '-1');
    target.focus({preventScroll: true});
    // A second link near the end of a guide may not trigger another scroll event.
    if (guideHeading || navigationSection) this.scheduleNavigationScroll();
    clearTimeout(this.searchHighlightTimer);
    this.searchHighlightTimer = setTimeout(() => target?.classList.remove('site-search-target'), 6500);
}
