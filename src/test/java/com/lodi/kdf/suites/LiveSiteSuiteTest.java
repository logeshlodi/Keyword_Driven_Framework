package com.lodi.kdf.suites;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.lodi.kdf.config.FrameworkConfig;
import com.lodi.kdf.executionengine.TestCaseRunner;
import com.lodi.kdf.utilities.TestCase;

/**
 * Runs the rows tagged {@code live} against the public OrangeHRM 5 demo. It needs the internet,
 * and the demo can be slow or change, so it runs on demand ({@code ./mvnw verify -Plive}) and
 * weekly in CI, not on every pull request.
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
