package io.github.logeshlodi.keyworddriven.actionkeywords;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.keyworddriven.config.FrameworkConfig;
import io.github.logeshlodi.keyworddriven.utils.TestStep;

/** The parts of ActionKeywords that need no browser. */
class ActionKeywordsTest {

    private final ActionKeywords keywords =
            new ActionKeywords(FrameworkConfig.of(Map.of(), Map.of(), new Properties()));

    @Test
    void keywordsBeforeOpenBrowserExplainWhatIsMissing() {
        TestStep step = new TestStep(2, "TC", "", "Go", "NA", "gotoURL", "https://example.org");

        assertThatThrownBy(() -> keywords.gotoURL(step)).hasMessageContaining("Add an openBrowser step");
    }

    @Test
    void noEvidenceWithoutABrowser() {
        assertThat(keywords.saveEvidence(Path.of("target", "evidence"), "x")).isEmpty();
    }

    @Test
    void closeWithoutABrowserIsSafe() {
        keywords.close();
        keywords.close();
    }

    @Test
    void xpathLiteralsHandleQuotes() {
        assertThat(ActionKeywords.xpathLiteral("QA Lead")).isEqualTo("'QA Lead'");
        assertThat(ActionKeywords.xpathLiteral("O'Brien")).isEqualTo("\"O'Brien\"");
        assertThat(ActionKeywords.xpathLiteral("say \"it's\"")).isEqualTo("concat('say \"it', \"'\", 's\"')");
    }
}
