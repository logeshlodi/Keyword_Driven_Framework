package com.lodi.kdf.executionengine;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lodi.kdf.actionkeywords.ActionKeywords;
import com.lodi.kdf.config.FrameworkConfig;
import com.lodi.kdf.utilities.ExcelUtilities;
import com.lodi.kdf.utilities.TestStep;

/**
 * The execution engine: reads each step and calls the Java method named in its Action Keyword
 * column.
 *
 * <p>How it grew (kept here because it is the core lesson of a keyword-driven framework):
 * <ol>
 *   <li>Version 1 (sheet "Sheet1" in the workbook) used an if/else chain:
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

    /** Runs one sheet of the workbook, the same way as the first version's main method. */
    public static void main(String[] args) throws Exception {
        FrameworkConfig config = FrameworkConfig.load();
        List<TestStep> steps = ExcelUtilities.readSteps(config.workbook(), config.sheet());
        LOG.info("Read {} steps from sheet '{}' of {}", steps.size(), config.sheet(), config.workbook());

        Engine engine = new Engine(KeywordRegistry.of(ActionKeywords.class));
        try (ActionKeywords keywords = new ActionKeywords(config)) {
            engine.run(steps, keywords);
        }
        LOG.info("All {} steps passed", steps.size());
    }
}
