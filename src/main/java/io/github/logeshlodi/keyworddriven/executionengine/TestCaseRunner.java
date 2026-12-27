package io.github.logeshlodi.keyworddriven.executionengine;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.logeshlodi.keyworddriven.actionkeywords.ActionKeywords;
import io.github.logeshlodi.keyworddriven.config.FrameworkConfig;
import io.github.logeshlodi.keyworddriven.utils.ExcelUtils;
import io.github.logeshlodi.keyworddriven.utils.TestCase;
import io.github.logeshlodi.keyworddriven.utils.TestStep;
import io.github.logeshlodi.keyworddriven.utils.Variables;

/**
 * Runs one test case from the TestCases sheet in its own browser.
 *
 * <p>Why one {@link ActionKeywords} per case: each case starts clean (test isolation), a
 * failing case cannot leave a half-logged-in browser for the next one, and cases can run in
 * parallel because nothing is shared.
 */
public final class TestCaseRunner {

    private static final Logger LOG = LoggerFactory.getLogger(TestCaseRunner.class);

    private final FrameworkConfig config;
    private final Variables variables;
    private final Engine engine = new Engine(KeywordRegistry.of(ActionKeywords.class));

    public TestCaseRunner(FrameworkConfig config, Map<String, String> variables) {
        this.config = config;
        this.variables = Variables.of(variables);
    }

    /** The cases to run: Run = Y, matching {@code kdf.tags} and {@code kdf.testCase} when set. */
    public List<TestCase> selectCases(Set<String> requiredTags) throws IOException {
        Set<String> tags = config.tags();
        Set<String> ids = config.testCaseIds();
        return ExcelUtils.readTestCases(config.workbook()).stream()
                .filter(TestCase::run)
                .filter(testCase -> testCase.tags().containsAll(requiredTags))
                .filter(testCase -> tags.isEmpty() || testCase.tags().stream().anyMatch(tags::contains))
                .filter(testCase -> ids.isEmpty() || ids.contains(testCase.id().toLowerCase(java.util.Locale.ROOT)))
                .toList();
    }

    public void run(TestCase testCase) throws IOException {
        List<TestStep> steps = ExcelUtils.readSteps(config.workbook(), testCase).stream()
                .map(variables::resolve)
                .toList();
        LOG.info("Running {} ({} steps)", testCase, steps.size());
        try (ActionKeywords keywords = new ActionKeywords(config)) {
            try {
                engine.run(steps, keywords);
            } catch (RuntimeException | Error failure) {
                List<java.nio.file.Path> evidence = keywords.saveEvidence(config.evidenceDir(), testCase.id());
                if (!evidence.isEmpty()) {
                    LOG.error("{} failed; evidence saved: {}", testCase.id(), evidence);
                }
                throw failure;
            }
        }
        LOG.info("Passed {}", testCase);
    }
}
