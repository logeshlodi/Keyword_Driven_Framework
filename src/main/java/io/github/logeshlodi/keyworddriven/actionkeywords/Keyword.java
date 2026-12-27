package io.github.logeshlodi.keyworddriven.actionkeywords;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method that a sheet can call by name in the Action Keyword column.
 *
 * <p>Why an annotation: the first engine called any public method whose name matched, which
 * included {@code getClass}, {@code wait} and {@code toString}. Now only methods that say
 * {@code @Keyword} are callable, and a keyword can have extra names for older sheets.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Keyword {

    /** Extra names that call the same method, matched without regard to case. */
    String[] aliases() default {};
}
