package com.lodi.kdf.actionkeywords;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lodi.kdf.config.FrameworkConfig;
import com.lodi.kdf.driver.BrowserFactory;
import com.lodi.kdf.driver.BrowserType;
import com.lodi.kdf.utilities.TestStep;

/**
 * The keyword library: each {@link Keyword} method is one action a sheet can ask for.
 *
 * <p>Changes from the first version, and why:
 * <ul>
 *   <li>Instance fields instead of {@code static WebDriver}: each test case gets its own
 *       ActionKeywords and its own browser, which is what makes parallel runs possible.</li>
 *   <li>Each keyword receives the {@link TestStep} it runs, instead of reading static fields.</li>
 *   <li>Explicit waits ({@link WebDriverWait}) replace a 300-second implicit wait set on every
 *       step. Selenium's documentation warns against mixing the two.</li>
 *   <li>{@link AutoCloseable}: the browser is always quit, even when a step fails.</li>
 * </ul>
 */
public class ActionKeywords implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(ActionKeywords.class);

    private final FrameworkConfig config;
    private WebDriver driver;
    private WebDriverWait wait;

    public ActionKeywords(FrameworkConfig config) {
        this.config = config;
    }

    /** Test Data: chrome, firefox or edge. {@code -Dkdf.browser} overrides it, for example in CI. */
    @Keyword
    public void openBrowser(TestStep step) {
        String browser = config.browserOverride().orElse(step.requiredData());
        LOG.info("Opening {} (headless={})", browser, config.headless());
        driver = BrowserFactory.create(BrowserType.from(browser), config.headless(), config.remoteUrl());
        wait = new WebDriverWait(driver, config.timeout());
    }

    /** Test Data: the URL to open. */
    @Keyword(aliases = "goToUrl")
    public void gotoURL(TestStep step) {
        driver().get(step.requiredData());
    }

    /** Types the Test Data into the element. */
    @Keyword(aliases = "typeText")
    public void enterText(TestStep step) {
        WebElement field = waiter().until(ExpectedConditions.visibilityOfElementLocated(step.requiredBy()));
        field.clear();
        field.sendKeys(step.requiredData());
    }

    /** Kept from the first sheet; same as enterText. */
    @Keyword
    public void enterUserName(TestStep step) {
        enterText(step);
    }

    /** Kept from the first sheet; same as enterText. The engine logs keywords, never Test Data, so the password stays out of the log. */
    @Keyword
    public void enterPassword(TestStep step) {
        enterText(step);
    }

    @Keyword
    public void click(TestStep step) {
        waiter().until(ExpectedConditions.elementToBeClickable(step.requiredBy())).click();
    }

    /**
     * Moves the mouse to a link, then clicks it. Uses the step's locator; the first version
     * always clicked the link "Directory" whatever the sheet said.
     */
    @Keyword
    public void clickLinks(TestStep step) {
        WebElement link = waiter().until(ExpectedConditions.elementToBeClickable(step.requiredBy()));
        new Actions(driver()).moveToElement(link).perform();
        link.click();
    }

    /** Picks the option whose visible text is the Test Data, in a native {@code <select>}. */
    @Keyword
    public void selectByVisibleText(TestStep step) {
        WebElement dropDown = waiter().until(ExpectedConditions.visibilityOfElementLocated(step.requiredBy()));
        new Select(dropDown).selectByVisibleText(step.requiredData());
    }

    /** Kept from the first sheet; same as selectByVisibleText. */
    @Keyword
    public void selectQALead(TestStep step) {
        selectByVisibleText(step);
    }

    /** Quits the browser. Optional: the engine also closes it at the end of a test case. */
    @Keyword(aliases = "closeURL")
    public void closeBrowser(TestStep step) {
        close();
    }

    /** The open browser; fails with a clear message when no openBrowser step ran first. */
    public WebDriver driver() {
        if (driver == null) {
            throw new IllegalStateException("No browser is open. Add an openBrowser step before this one.");
        }
        return driver;
    }

    private WebDriverWait waiter() {
        driver();
        return wait;
    }

    @Override
    public void close() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
                wait = null;
            }
        }
    }
}
