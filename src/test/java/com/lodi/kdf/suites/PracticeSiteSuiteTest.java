package com.lodi.kdf.suites;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.lodi.kdf.config.FrameworkConfig;
import com.lodi.kdf.executionengine.TestCaseRunner;
import com.lodi.kdf.practice.PracticeSite;
import com.lodi.kdf.utilities.TestCase;

/**
 * Runs every TestCases row tagged {@code practice} against the local Practice HRM site, one
 * JUnit test per row, so reports and IDEs show each case by name.
 *
 * <p>Run it with {@code ./mvnw verify -Pui}. Add {@code -Dkdf.headless=true},
 * {@code -Dkdf.browser=firefox} or {@code -Dkdf.tags=smoke} as needed.
 */
@Tag("ui")
class PracticeSiteSuiteTest {

    private static PracticeSite site;
    private static TestCaseRunner runner;

    @BeforeAll
    static void startSite() {
        site = PracticeSite.start();
        runner = new TestCaseRunner(FrameworkConfig.load(), Map.of("baseUrl", site.baseUrl()));
    }

    @AfterAll
    static void stopSite() {
        if (site != null) {
            site.close();
        }
    }

    static List<TestCase> practiceCases() throws IOException {
        return new TestCaseRunner(FrameworkConfig.load(), Map.of()).selectCases(Set.of("practice"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("practiceCases")
    void runs(TestCase testCase) throws IOException {
        runner.run(testCase);
    }
}
