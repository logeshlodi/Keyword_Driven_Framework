package io.github.logeshlodi.keyworddriven.driver;

import java.util.Arrays;
import java.util.Locale;

/** Browsers the framework can start. Opera was dropped because Selenium no longer supports it. */
public enum BrowserType {
    CHROME, FIREFOX, EDGE;

    /** Accepts the names people type in a sheet, such as chrome, Firefox or MicrosoftEdge. */
    public static BrowserType from(String name) {
        String key = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        return switch (key) {
            case "chrome", "googlechrome" -> CHROME;
            case "firefox", "ff" -> FIREFOX;
            case "edge", "msedge", "microsoftedge" -> EDGE;
            default -> throw new IllegalArgumentException("Unknown browser '" + name + "'. Use one of: "
                    + Arrays.stream(values()).map(type -> type.name().toLowerCase(Locale.ROOT)).toList());
        };
    }
}
