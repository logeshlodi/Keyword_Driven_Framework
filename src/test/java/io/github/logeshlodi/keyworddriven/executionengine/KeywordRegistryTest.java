package io.github.logeshlodi.keyworddriven.executionengine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.keyworddriven.actionkeywords.ActionKeywords;
import io.github.logeshlodi.keyworddriven.actionkeywords.Keyword;
import io.github.logeshlodi.keyworddriven.constants.Constants;
import io.github.logeshlodi.keyworddriven.utils.ExcelUtils;
import io.github.logeshlodi.keyworddriven.utils.TestStep;

class KeywordRegistryTest {

    private final KeywordRegistry registry = KeywordRegistry.of(ActionKeywords.class);

    @Test
    void everyKeywordInTheRunnableSheetsExists() throws IOException {
        for (String sheet : Constants.RUNNABLE_SHEETS) {
            for (TestStep step : ExcelUtils.readSteps(Constants.DEFAULT_WORKBOOK, sheet)) {
                assertThat(registry.find(step.keyword())).as(sheet + " " + step).isPresent();
            }
        }
    }

    @Test
    void lookupIgnoresCaseAndKnowsAliases() {
        assertThat(registry.find("OPENBROWSER")).isPresent();
        assertThat(registry.find("closeURL")).isEqualTo(registry.find("closeBrowser"));
    }

    @Test
    void onlyAnnotatedMethodsAreKeywords() {
        // The first engine would happily call getClass, wait or notify from a sheet.
        assertThat(registry.find("toString")).isEmpty();
        assertThat(registry.find("driver")).isEmpty();
        assertThat(registry.find("close")).isEmpty();
    }

    @Test
    void unknownKeywordNamesTheRowAndTheKnownKeywords() {
        TestStep step = new TestStep(7, "TC06", "Login", "Click it", "NA", "clickDirectory", "NA");

        assertThatThrownBy(() -> registry.require(step))
                .hasMessageContaining("Unknown keyword 'clickDirectory' at row 7")
                .hasMessageContaining("openbrowser");
    }

    @Test
    void duplicateNamesAreRejected() {
        assertThatThrownBy(() -> KeywordRegistry.of(Duplicates.class)).hasMessageContaining("declared twice");
    }

    @Test
    void wrongSignaturesAreRejected() {
        assertThatThrownBy(() -> KeywordRegistry.of(WrongSignature.class)).hasMessageContaining("one TestStep");
    }

    public static class Duplicates {
        @Keyword
        public void open(TestStep step) {
        }

        @Keyword(aliases = "OPEN")
        public void start(TestStep step) {
        }
    }

    public static class WrongSignature {
        @Keyword
        public void open() {
        }
    }
}
