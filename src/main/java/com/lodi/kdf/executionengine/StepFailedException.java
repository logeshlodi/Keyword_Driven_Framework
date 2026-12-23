package com.lodi.kdf.executionengine;

import com.lodi.kdf.utilities.TestStep;

/** A keyword failed. The message names the sheet row so the failing step is easy to find. */
public class StepFailedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final transient TestStep step;

    public StepFailedException(TestStep step, Throwable cause) {
        super("Step failed at " + step + ", keyword '" + step.keyword() + "': " + cause.getMessage(), cause);
        this.step = step;
    }

    public TestStep step() {
        return step;
    }
}
