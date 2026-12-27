package io.github.logeshlodi.keyworddriven.executionengine;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import io.github.logeshlodi.keyworddriven.actionkeywords.Keyword;
import io.github.logeshlodi.keyworddriven.utils.TestStep;

/**
 * Finds the {@link Keyword} methods of a library class once and looks them up by name.
 *
 * <p>Why: the first engine looped over every public method for every row. Building a map once
 * is faster, makes the lookup case-insensitive in one place, and lets us reject mistakes when
 * the framework starts: two keywords with the same name, or a keyword with the wrong signature.
 */
public final class KeywordRegistry {

    private final Class<?> library;
    private final Map<String, Method> keywords;

    private KeywordRegistry(Class<?> library, Map<String, Method> keywords) {
        this.library = library;
        this.keywords = Collections.unmodifiableMap(keywords);
    }

    public static KeywordRegistry of(Class<?> library) {
        Map<String, Method> found = new TreeMap<>();
        for (Method method : library.getMethods()) {
            Keyword annotation = method.getAnnotation(Keyword.class);
            if (annotation == null) {
                continue;
            }
            if (Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 1
                    || method.getParameterTypes()[0] != TestStep.class) {
                throw new IllegalStateException("@Keyword method " + method.getName()
                        + " must be a public instance method that takes one TestStep");
            }
            register(found, method.getName(), method);
            for (String alias : annotation.aliases()) {
                register(found, alias, method);
            }
        }
        if (found.isEmpty()) {
            throw new IllegalStateException(library.getName() + " has no @Keyword methods");
        }
        return new KeywordRegistry(library, found);
    }

    private static void register(Map<String, Method> found, String name, Method method) {
        Method previous = found.putIfAbsent(key(name), method);
        if (previous != null && !previous.equals(method)) {
            throw new IllegalStateException("Keyword '" + name + "' is declared twice: "
                    + previous.getName() + " and " + method.getName());
        }
    }

    private static String key(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    public Optional<Method> find(String keyword) {
        return Optional.ofNullable(keywords.get(key(keyword)));
    }

    /** The method for a step's keyword, or an error that lists the keywords that exist. */
    public Method require(TestStep step) {
        return find(step.keyword()).orElseThrow(() -> new IllegalArgumentException("Unknown keyword '"
                + step.keyword() + "' at " + step + ". Known keywords: " + names()));
    }

    /** All names, aliases included, in lower case and sorted. */
    public java.util.Set<String> names() {
        return keywords.keySet();
    }

    public Class<?> library() {
        return library;
    }
}
