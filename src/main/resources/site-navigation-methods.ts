private isGuideHeading(element: HTMLElement): boolean {
    return element.matches('.indexed-guide :is(h2, h3.guide-subsection)[data-search-anchor]')
        && !element.closest('.page-intro-banner, wa-details');
}

// Search the complete module catalog, including chapters hidden by the current bookmark.
filterModules(event: Event) {
    const input = event.target as HTMLElement & {value: string};
    if (!input.matches('.module-guide .page-filter')) return;
    const guide = input.closest<HTMLElement>('.module-guide');
    if (!guide) return;
    const query = event.type === 'wa-clear' ? '' : input.value.trim().toLowerCase();
    this.showModuleResults(guide, query);
}

private showModuleResults(guide: HTMLElement, query: string) {
    let count = 0;
    guide.querySelectorAll<HTMLElement>('.module-card').forEach(card => {
        const matches = !query || (card.textContent || '').toLowerCase().includes(query);
        card.toggleAttribute('data-page-filter-hidden', !matches);
        if (matches) count++;
    });
    guide.toggleAttribute('data-filtering', !!query);
    guide.querySelector('.module-status')!.textContent = query
        ? (count ? count + (count === 1 ? ' matching module' : ' matching modules') : 'No matching modules. Try a name or artifact ID.')
        : '';
    guide.querySelectorAll<HTMLElement>('.content-section').forEach(section => {
        section.hidden = !!query && !section.querySelector('.module-card:not([data-page-filter-hidden])');
    });
    guide.querySelectorAll<HTMLElement>('[data-guide-chapter]').forEach(chapter => {
        chapter.hidden = !chapter.querySelector('.content-section:not([hidden])');
    });
    guide.dataset['activeChapter'] = query ? 'Matching modules' : '';
    guide.querySelector('.guide-contents')?.remove();
    this.document.querySelector('wa-page > [slot="aside"] .guide-index')?.remove();
    if (!query) this.selectGuideChapter(guide.parentElement!);
    this.scheduleNavigationScroll();
}

// Resolve both old section fragments and search hits inside a chapter before measuring it.
private selectGuideChapter(main: Element) {
    const guide = main.querySelector<HTMLElement>('.chapter-guide');
    if (!guide || guide.hasAttribute('data-filtering')) return;
    const fragment = this.router.parseUrl(this.router.url).fragment;
    const target = fragment ? this.document.getElementById(fragment) : null;
    const chapters = Array.from(guide.querySelectorAll<HTMLElement>(':scope > [data-guide-chapter]'));
    const selected = chapters.find(chapter => target && chapter.contains(target)) || chapters[0];
    if (!selected || guide.dataset['activeChapter'] === selected.dataset['guideChapter']) return;
    guide.dataset['activeChapter'] = selected.dataset['guideChapter'];
    for (const chapter of chapters) chapter.hidden = chapter !== selected;
    guide.querySelector('.guide-contents')?.remove();
    this.document.querySelector('wa-page > [slot="aside"] .guide-index')?.remove();
    const id = target?.closest('.content-section')?.id || selected.querySelector('.content-section')?.id;
    if (id) {
        this.navigationFragment.set(id);
    }
}

// The page owns the compact index. Move its links to the shared aside on wide screens.
private guideSections(main: Element, route: string): HTMLElement[] {
    const guide = main.querySelector<HTMLElement>('.indexed-guide');
    const aside = this.document.querySelector('wa-page > [slot="aside"]');
    if (!guide || !aside) {
        aside?.querySelector('.guide-index')?.remove();
        return [];
    }
    let compact = guide.querySelector('wa-details.guide-contents');
    if (!compact) {
        const headings = Array.from(guide.querySelectorAll<HTMLElement>('[data-search-anchor], .guide-module-group'))
            .filter(h => (this.isGuideHeading(h) || h.matches('.guide-module-group'))
                && !h.closest('[data-guide-chapter][hidden], .content-section[hidden]'));
        if (!headings.length) return [];
        aside.querySelector('.guide-index')?.remove();
        compact = this.document.createElement('wa-details');
        compact.className = 'guide-contents';
        compact.setAttribute('summary', 'On this page');
        const nav = this.document.createElement('nav');
        nav.className = 'guide-index';
        nav.setAttribute('aria-label', 'On this page');
        const label = this.document.createElement('strong');
        label.textContent = guide.dataset['activeChapter'] || 'On this page';
        nav.append(label);
        for (const heading of headings) {
            const link = this.document.createElement('a');
            if (heading.matches('h3, .guide-module-group')) link.className = 'guide-subsection-link';
            link.textContent = heading.getAttribute('summary') || heading.textContent;
            link.href = '/' + route + '#' + heading.id;
            link.addEventListener('click', event => this.openNavigationSection(event, route, heading.id));
            nav.append(link);
        }
        compact.append(nav);
        guide.querySelector('.page-intro-banner')!.after(compact);
    }
    const nav = compact.querySelector('.guide-index') || aside.querySelector('.guide-index')!;
    const host = window.innerWidth >= 1100 ? aside : compact;
    if (nav.parentElement !== host) host.append(nav);
    return Array.from(nav.querySelectorAll('a'), link => this.document.getElementById(link.hash.slice(1))!)
        .filter(section => section?.getClientRects().length);
}

scheduleNavigationScroll() {
    if (this.navigationScrollFrame) return;
    this.navigationScrollFrame = requestAnimationFrame(() => {
        this.navigationScrollFrame = 0;
        const route = this.activeNavigation();
        const main = this.document.querySelector('wa-page > main');
        if (!main) return;
        this.selectGuideChapter(main);
        const guide = this.guideSections(main, route);
        const sections = guide.length ? guide : (this.navigationAnchors[route] || [])
            .map(id => this.document.getElementById(id))
            .filter((element): element is HTMLElement => !!element && main.contains(element) && element.getClientRects().length > 0);
        if (!sections.length) return;
        const header = this.document.querySelector('wa-page > [slot="header"]');
        const threshold = Math.max(0, header?.getBoundingClientRect().bottom || 0) + 24;
        const positioned = sections.map(element => ({element, top: element.getBoundingClientRect().top}))
            .sort((a, b) => a.top - b.top);
        let current = positioned[0].element;
        for (const section of positioned) {
            if (section.top <= threshold) current = section.element;
        }
        const scrolling = this.document.scrollingElement;
        if (scrolling && scrolling.scrollTop <= 0) {
            // Before the kit upgrades, every heading can share the same offset.
            if (!guide.length && !this.router.parseUrl(this.router.url).fragment) {
                this.navigationFragment.set('');
                return;
            }
            current = sections[0];
        } else if (scrolling && scrolling.scrollTop + scrolling.clientHeight >= scrolling.scrollHeight - 2) {
            // Several links can share the last scroll position on a tall screen.
            const selected = guide.find(heading => (heading === this.document.activeElement
                || heading.closest('.content-section') === this.document.activeElement)
                && heading.getBoundingClientRect().top >= threshold - 10);
            current = selected ?? positioned[positioned.length - 1].element;
        }
        // Restoring scroll and upgrading the kit can shift a focused bookmark below
        // the header. Keep its branch until the user scrolls away from that heading.
        const focused = positioned.find(({element}) =>
            element === this.document.activeElement || element.closest('.content-section') === this.document.activeElement);
        if (focused && focused.top >= threshold - 24 && focused.top < threshold + window.innerHeight * .15) {
            current = focused.element;
        }
        if (guide.length) {
            const section = current.closest('[data-guide-chapter] :is(.content-section, .guide-module-group)');
            if (section && this.navigationFragment() !== section.id) {
                this.navigationFragment.set(section.id);
            }
            const active = this.document.querySelector<HTMLAnchorElement>('.guide-index a[aria-current]');
            if (active?.hash !== '#' + current.id) {
                active?.removeAttribute('aria-current');
                this.document.querySelector('.guide-index a[href$="#' + current.id + '"]')
                    ?.setAttribute('aria-current', 'location');
            }
            return;
        }
        if (this.navigationFragment() !== current.id) {
            this.navigationFragment.set(current.id);
        }
    });
}

keepNavigationExpanded(event: KeyboardEvent) {
    const item = event.target as HTMLElement;
    if (!item.matches('wa-tree-item[expanded]')) return;
    if (event.key === (item.matches(':dir(rtl)') ? 'ArrowRight' : 'ArrowLeft')) {
        event.preventDefault();
        event.stopPropagation();
    }
}

onNavigationPageClick(event: MouseEvent) {
    if (event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
    window.scrollTo({top: 0, behavior: 'instant'});
    const page = this.document.querySelector('wa-page') as any;
    if (page) page.navOpen = false;
}

openNavigationSection(event: MouseEvent, route: string, anchor: string) {
    if (event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
    event.preventDefault();
    void this.openSearchResult({route, anchor});
}
