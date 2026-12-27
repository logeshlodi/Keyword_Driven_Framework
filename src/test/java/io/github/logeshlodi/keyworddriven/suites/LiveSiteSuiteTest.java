package io.github.logeshlodi.keyworddriven.suites;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import io.github.logeshlodi.keyworddriven.config.FrameworkConfig;
import io.github.logeshlodi.keyworddriven.executionengine.TestCaseRunner;
import io.github.logeshlodi.keyworddriven.utils.TestCase;

/**
 * Runs the rows tagged {@code live} against public demo sites: the OrangeHRM 5 demo, Tricentis'
 * Demo Web Shop and the-internet.herokuapp.com. It needs the internet, and the demos can be slow
 * or change, so it runs on demand ({@code ./mvnw verify -Plive}), weekly, and on pull requests
 * that change the workbook or the keywords, not as a blocking check.
 *
 * <p>Dec 2026: this suite ran only LIVE_01 while PRAC_01 to PRAC_04 ran only on the local site.
 * Each practice case now has a live twin (LIVE_02 to LIVE_05) that teaches the same keywords on
 * a real page; {@code WorkbookTest.everyPracticeCaseHasALiveTwin} keeps it that way.
 */
@Tag("live")
class LiveSiteSuiteTest {

    static List<TestCase> liveCases() throws IOException {
        return new TestCaseRunner(FrameworkConfig.load(), Map.of()).selectCases(Set.of("live"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("liveCases")
    void runs(TestCase testCase) throws IOException {
        new TestCaseRunner(FrameworkConfig.load(), Map.of()).run(testCase);
    }
}
