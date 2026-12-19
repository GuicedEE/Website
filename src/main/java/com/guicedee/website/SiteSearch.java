package com.guicedee.website;

import com.jwebmp.core.base.angular.components.NgFor;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.webawesome.components.Size;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.select.WaSelectOption;
import com.jwebmp.webawesomepro.components.combobox.WaCombobox;
import com.jwebmp.webawesome.components.text.WaText;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** The same search controls appear above Home on desktop and in the mobile drawer. */
final class SiteSearch extends DivSimple<SiteSearch> {
    SiteSearch(String location) {
        setTag("search");
        addClass("site-search");
        addAttribute("aria-label", "Search Guiced documentation");
        var input = new WaCombobox<>();
        input.setPlaceholder("Search…");
        input.setSize(Size.Medium);
        input.addAttribute("[withClear]", "true");
        input.addAttribute("autocomplete", "list");
        input.addAttribute("aria-label", "Search Guiced");
        // Supply the ranked local options through the combobox's dynamic options API.
        input.setServer(true);
        input.setFilterDebounce(0);
        // Reopening sends an empty request query even when the field still contains text.
        input.setOptionsRequestEvent("updateSiteSearch($any($event.target).inputValue); $any($event.target).loading = false");
        input.addAttribute("(change)", "selectSiteSearch($any($event.target))");
        input.setNoResultsSlot(new WaText<>().setText("No matches. Try a module, feature or annotation."));
        input.setEmptySlot(new WaText<>().setText("Type to search documentation."));
        var icon = new WaIcon<>();
        icon.setSrc("/search.svg");
        icon.addClass("site-search-icon");
        icon.addAttribute("aria-hidden", "true");
        input.setStart(icon);
        input.setID("site-search-" + location);
        add(input);

        var rows = new NgFor<>("result", "searchResults", "result.route + '#' + result.anchor");
        var result = new WaSelectOption<>();
        result.addClass("site-search-result");
        result.addAttribute("[value]", "result.route + '#' + result.anchor");
        result.addAttribute("[label]", "result.title");
        result.addAttribute("[attr.aria-label]", "result.page + ': ' + result.title");
        result.addAttribute("[attr.data-search-destination]", "result.route + '#' + result.anchor");
        result.add(new WaText<>()
                .setTag("span")
                .setWaCaption("s")
                .setText("{{result.page}}")
                .addClass("site-search-page"));
        result.add(new WaText<>()
                .setTag("span")
                .setWaBody("s")
                .setText("{{result.title}}")
                .addClass("site-search-title"));
        result.add(new WaText<>()
                .setTag("span")
                .setWaCaption("s")
                .setText("{{result.snippet}}")
                .addClass("site-search-snippet"));
        rows.add(result);
        input.add(rows);
    }

    static String fields() {
        return """
                searchResults: Array<{route: string; page: string; anchor: string; title: string; text: string; snippet: string}> = [];
                private searchRevealToken = 0;
                private siteNavigationSubscription?: {unsubscribe(): void};
                private searchHighlightTimer?: ReturnType<typeof setTimeout>;
                """ + "private searchEntries = " + SiteSearchIndex.javascript() + ";";
    }

    static String methods() {
        try (var input = SiteSearch.class.getResourceAsStream("/site-search-methods.ts")) {
            if (input == null) throw new IllegalStateException("Missing site search methods");
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException error) {
            throw new IllegalStateException(error);
        }
    }
}
