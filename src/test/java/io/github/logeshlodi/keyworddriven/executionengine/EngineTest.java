package io.github.logeshlodi.keyworddriven.executionengine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.keyworddriven.actionkeywords.Keyword;
import io.github.logeshlodi.keyworddriven.utils.TestStep;

/** Runs the engine against a fake keyword library, so no browser is needed. */
class EngineTest {

    private final Engine engine = new Engine(KeywordRegistry.of(RecordingKeywords.class));

    @Test
    void callsTheKeywordOfEachStepInOrder() {
        RecordingKeywords library = new RecordingKeywords();

        engine.run(List.of(step(2, "openBrowser", "chrome"), step(3, "GOTOURL", "https://example.org")), library);

        assertThat(library.calls).containsExactly("openBrowser chrome", "gotoURL https://example.org");
    }

    @Test
    void stopsAtTheFirstFailureAndNamesTheRow() {
        RecordingKeywords library = new RecordingKeywords();
        List<TestStep> steps = List.of(step(2, "openBrowser", "chrome"), step(3, "fail", "NA"),
                step(4, "gotoURL", "https://example.org"));

        assertThatThrownBy(() -> engine.run(steps, library))
                .isInstanceOf(StepFailedException.class)
                .hasMessageContaining("row 3")
                .hasMessageContaining("boom")
                .hasRootCauseInstanceOf(IllegalStateException.class);
        assertThat(library.calls).containsExactly("openBrowser chrome");
    }

    @Test
    void unknownKeywordFailsInsteadOfBeingSkipped() {
        assertThatThrownBy(() -> engine.run(List.of(step(2, "clickSearch", "NA")), new RecordingKeywords()))
                .hasMessageContaining("Unknown keyword 'clickSearch'");
    }

    @Test
    void rejectsALibraryOfTheWrongType() {
        assertThatThrownBy(() -> engine.run(List.of(), "not a library")).hasMessageContaining("Library must be");
    }

    private static TestStep step(int row, String keyword, String data) {
        return new TestStep(row, "TC0" + row, "Demo", "step " + row, "NA", keyword, data);
    }

    public static class RecordingKeywords {
        final List<String> calls = new ArrayList<>();

        @Keyword
        public void openBrowser(TestStep step) {
            calls.add("openBrowser " + step.data());
        }

        @Keyword
        public void gotoURL(TestStep step) {
            calls.add("gotoURL " + step.data());
        }

        @Keyword
        public void fail(TestStep step) {
            throw new IllegalStateException("boom");
        }
    }
}
