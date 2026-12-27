package io.github.logeshlodi.keyworddriven.executionengine;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.logeshlodi.keyworddriven.config.FrameworkConfig;
import io.github.logeshlodi.keyworddriven.practice.PracticeSite;
import io.github.logeshlodi.keyworddriven.utils.TestCase;
import io.github.logeshlodi.keyworddriven.utils.TestStep;

/**
 * The execution engine: reads each step and calls the Java method named in its Action Keyword
 * column.
 *
 * <p>How it grew (kept here because it is the core lesson of a keyword-driven framework):
 * <ol>
 *   <li>Version 1 (sheet "Legacy_v1" in the workbook) used an if/else chain:
 *       {@code if (keyword.equalsIgnoreCase("openBrowser")) ActionKeywords.openBrowser(); else if ...}.
 *       Every new keyword meant editing the engine.</li>
 *   <li>Version 2 used reflection: loop over {@code getMethods()} and invoke the one whose name
 *       matches. New keywords need no engine change, which is the point of the pattern.</li>
 *   <li>This version keeps reflection, but through {@link KeywordRegistry}: only
 *       {@code @Keyword} methods are callable, unknown keywords fail with the row number instead
 *       of being skipped silently, and the browser is always closed.</li>
 * </ol>
 */
public class Engine {

    private static final Logger LOG = LoggerFactory.getLogger(Engine.class);

    private final KeywordRegistry registry;

    public Engine(KeywordRegistry registry) {
        this.registry = registry;
    }

    /** Runs every step in order on one keyword library. Stops at the first failing step. */
    public void run(List<TestStep> steps, Object library) {
        if (!registry.library().isInstance(library)) {
            throw new IllegalArgumentException("Library must be a " + registry.library().getName());
        }
        steps.forEach(step -> execute(step, library));
    }

    public void execute(TestStep step, Object library) {
        Method method = registry.require(step);
        LOG.info("{} -> {}", step, step.keyword());
        try {
            method.invoke(library, step);
        } catch (InvocationTargetException e) {
            throw new StepFailedException(step, e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Keyword method is not accessible: " + method, e);
        }
    }

    /**
     * The driver script: runs every test case whose Run column is Y, each in its own browser,
     * then prints a summary. The Practice HRM site starts first so {@code ${baseUrl}} works.
     * Filters: {@code -Dkdf.tags=smoke} and {@code -Dkdf.testCase=PRAC_01}.
     */
    public static void main(String[] args) throws Exception {
        FrameworkConfig config = FrameworkConfig.load();
        Map<String, String> failures = new LinkedHashMap<>();
        int passed = 0;
        try (PracticeSite site = PracticeSite.start()) {
            TestCaseRunner runner = new TestCaseRunner(config, Map.of("baseUrl", site.baseUrl()));
            List<TestCase> cases = runner.selectCases(Set.of());
            LOG.info("{} test cases selected from {}", cases.size(), config.workbook());
            for (TestCase testCase : cases) {
                try {
                    runner.run(testCase);
                    passed++;
                } catch (RuntimeException | AssertionError e) {
                    failures.put(testCase.id(), e.getMessage());
                }
            }
        }
        LOG.info("Summary: {} passed, {} failed", passed, failures.size());
        failures.forEach((id, message) -> LOG.error("FAILED {}: {}", id, message));
        if (!failures.isEmpty()) {
            throw new IllegalStateException(failures.size() + " test case(s) failed: " + failures.keySet());
        }
    }
}
