package com.guicedee.website;

import com.jwebmp.webawesome.components.WaTemplate;
import com.jwebmp.webawesome.components.codehighlighter.WaCodeHighlighter;

/** Preserve the original language and source for downloadable Markdown and site search. */
public final class CodeSample extends WaCodeHighlighter<CodeSample> {
    private final String markdown;

    public CodeSample(String source, String language) {
        this(source, language, null);
    }

    public static CodeSample bilingual(String java, String kotlin) {
        return new CodeSample(java, "java", kotlin);
    }

    private CodeSample(String source, String language, String kotlin) {
        boolean descriptor = "jpms".equals(language);
        markdown = "```" + (descriptor ? "java" : language) + "\n" + source + "\n```"
                + (kotlin == null ? "" : "\n\n```kotlin\n" + kotlin + "\n```");
        if (kotlin != null) {
            bindCode("app.useKotlin() ? " + WaTemplate.literal(kotlin) + " : app.formatJava(" + WaTemplate.literal(source) + ")");
            addAttribute("[language]", "app.useKotlin() ? 'kotlin' : 'java'");
        } else if (descriptor) {
            addAttribute("[language]", "app.moduleLanguage()");
            bindCode("app.formatJava(" + WaTemplate.literal(source) + ")");
        } else if ("java".equals(language)) {
            setLanguage(language);
            bindCode("app.formatJava(" + WaTemplate.literal(source) + ")");
        } else {
            String grammar = switch (language) {
                case "xml" -> "html";
                case "properties" -> "ini";
                case "groovy", "text", "plaintext", "console" -> "";
                default -> language;
            };
            if (!grammar.isEmpty()) setLanguage(grammar);
            if (source.contains("2.7.0") || source.contains("mavenCentral()")) {
                bindCode("app.versioned(" + WaTemplate.literal(source) + ")");
            } else {
                setCode(source);
            }
        }
        setWrap(true);
        setWithoutDedent(true);
    }

    String markdown() {
        return markdown;
    }
}
