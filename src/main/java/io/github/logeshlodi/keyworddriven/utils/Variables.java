package io.github.logeshlodi.keyworddriven.utils;

import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Replaces placeholders in a cell before the keyword runs.
 * <ul>
 *   <li>{@code ${baseUrl}}: a value the run provides, such as the practice site's address.</li>
 *   <li>{@code ${env:NAME}}: an environment variable, so real passwords never go in the workbook.</li>
 * </ul>
 * Why: the same sheet then runs on a laptop, in CI and against other environments.
 */
public final class Variables {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)}");

    private final Map<String, String> values;
    private final UnaryOperator<String> environment;

    public Variables(Map<String, String> values, UnaryOperator<String> environment) {
        this.values = Map.copyOf(values);
        this.environment = environment;
    }

    public static Variables of(Map<String, String> values) {
        return new Variables(values, System::getenv);
    }

    public String resolve(String text) {
        Matcher matcher = PLACEHOLDER.matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String name = matcher.group(1).trim();
            String value = name.startsWith("env:") ? environment.apply(name.substring(4)) : values.get(name);
            if (value == null) {
                throw new IllegalArgumentException("No value for ${" + name + "} in '" + text + "'");
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    public TestStep resolve(TestStep step) {
        return new TestStep(step.rowNumber(), step.testCaseId(), step.testCaseName(), step.description(),
                resolve(step.locator()), step.keyword(), resolve(step.data()));
    }
}
