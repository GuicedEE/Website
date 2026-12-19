package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;

@NgComponent("guicedee-ai-skills")
@NgRoutable(path = "platform/ai-skills")
public class AiSkillsPage extends WebsitePage<AiSkillsPage> implements INgComponent<AiSkillsPage> {
    public AiSkillsPage() {
        add(buildAiSkillsSection());
    }

    private WaStack<?> buildAiSkillsSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        content.add(infoNote("**Zero-shot support** — Attach `llms.txt` to your first prompt to give your AI assistant an overview of Guiced and links to the module guides. No skill installation is required."));
        var downloads = new WaCluster<>();
        var reference = new WaButton<>("Download llms.txt", Variant.Brand);
        reference.setAsLink("/llms.txt", null, "llms.txt");
        downloads.add(reference);
        content.add(downloads);

        content.add(infoNote("Choose individual skills for Guiced, JWebMP, EntityAssist or ActivityMaster from the [skills marketplace](https://github.com/GuicedEE/ai-rules)."));

        content.add(codeBlockWithTitle("Install APM — Windows (PowerShell)", "irm https://aka.ms/apm-windows | iex", "powershell"));
        content.add(codeBlockWithTitle("Install APM — Linux and macOS", "curl -sSL https://aka.ms/apm-unix | sh", "bash"));
        content.add(richText("Open a new terminal in your application directory after installing APM.", "m"));
        content.add(codeBlockWithTitle("Install AI development skills with APM — all platforms", """
                        apm --version
                        apm marketplace add GuicedEE/ai-rules
                        apm install guicedee-inject@guicedee-ai-rules
                        """, "bash"));
        content.add(richText("In [App Builder](/builder), select **Include APM skills** to add skills for your modules and runtime. Native Image and jlink each include their own skill. You can also add WebAssembly guidance for browser Wasm GC or standalone WASI.", "m"));
        content.add(codeBlockWithTitle("Install individual runtime skills", """
                        apm install guicedee-native-image@guicedee-ai-rules
                        apm install guicedee-jlink@guicedee-ai-rules
                        apm install guicedee-webassembly@guicedee-ai-rules
                        """, "bash"));
        var skillLinks = new WaCluster<>();
        skillLinks.setGap(PageSize.Small);
        var skills = new WaButton<>(escapeAngular("Browse the AI skills marketplace"), Variant.Brand);
        skills.setAsLink("https://github.com/GuicedEE/ai-rules", "_blank", null);
        skillLinks.add(skills);
        var apmGuide = new WaButton<>(escapeAngular("Install APM"), Variant.Neutral);
        apmGuide.setAppearance(Appearance.Outlined);
        apmGuide.setAsLink("https://microsoft.github.io/apm/getting-started/installation/", "_blank", null);
        skillLinks.add(apmGuide);
        content.add(skillLinks);

        return platformPage(PlatformTopic.AI_SKILLS,
                "Give your AI assistant Guiced context",
                "Start with llms.txt or install skills with Agent Package Manager to share project conventions across your team.",
                content);
    }
}
