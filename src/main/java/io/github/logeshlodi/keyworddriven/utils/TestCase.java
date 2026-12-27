package io.github.logeshlodi.keyworddriven.utils;

import java.util.Set;

/**
 * One row of the TestCases sheet: which steps sheet holds the case, whether to run it, and its
 * tags (for example smoke, regression, live) so a run can pick a subset.
 */
public record TestCase(String id, String description, String stepsSheet, boolean run, Set<String> tags) {

    public TestCase {
        tags = Set.copyOf(tags);
    }

    @Override
    public String toString() {
        return id + " " + description;
    }
}
