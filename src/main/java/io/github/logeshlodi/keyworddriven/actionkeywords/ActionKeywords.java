package io.github.logeshlodi.keyworddriven.actionkeywords;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.logeshlodi.keyworddriven.config.FrameworkConfig;
import io.github.logeshlodi.keyworddriven.driver.BrowserFactory;
import io.github.logeshlodi.keyworddriven.driver.BrowserType;
import io.github.logeshlodi.keyworddriven.utils.TestStep;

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

    /** Waits until the element is shown; for content that appears after a delay. */
    @Keyword
    public void waitForVisible(TestStep step) {
        waiter().until(ExpectedConditions.visibilityOfElementLocated(step.requiredBy()));
    }

    /** Checks that the element's text contains the Test Data, waiting for it to appear. */
    @Keyword(aliases = "assertText")
    public void verifyText(TestStep step) {
        By by = step.requiredBy();
        String expected = step.requiredData();
        try {
            waiter().until(ExpectedConditions.textToBePresentInElementLocated(by, expected));
        } catch (org.openqa.selenium.TimeoutException e) {
            String actual = driver().findElements(by).stream().findFirst().map(WebElement::getText).orElse("<no element>");
            throw new AssertionError("Expected text containing '" + expected + "' in " + by + " but was '" + actual + "'", e);
        }
    }

    /** Checks that the page title equals the Test Data. */
    @Keyword(aliases = "assertTitle")
    public void verifyTitle(TestStep step) {
        String expected = step.requiredData();
        try {
            waiter().until(ExpectedConditions.titleIs(expected));
        } catch (org.openqa.selenium.TimeoutException e) {
            throw new AssertionError("Expected title '" + expected + "' but was '" + driver().getTitle() + "'", e);
        }
    }

    /**
     * Picks an option in a dropdown built from divs (OrangeHRM 5, React or Angular widgets), where
     * Selenium's Select class cannot help: click the locator to open it, then click the element
     * with role="option" whose text is the Test Data.
     */
    @Keyword
    public void selectFromCustomDropdown(TestStep step) {
        waiter().until(ExpectedConditions.elementToBeClickable(step.requiredBy())).click();
        By option = By.xpath("//*[@role='option'][normalize-space()=" + xpathLiteral(step.requiredData()) + "]");
        waiter().until(ExpectedConditions.elementToBeClickable(option)).click();
    }

    /** Accepts a JavaScript alert; when Test Data is given, checks the alert's text first. */
    @Keyword
    public void acceptAlert(TestStep step) {
        Alert alert = waiter().until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        if (step.hasData() && !text.equals(step.data())) {
            throw new AssertionError("Expected alert '" + step.data() + "' but was '" + text + "'");
        }
    }

    /** Saves a screenshot named by the Test Data (or the test case ID) under the evidence folder. */
    @Keyword
    public void takeScreenshot(TestStep step) {
        String name = step.hasData() ? step.data() : step.testCaseId() + "-row" + step.rowNumber();
        saveEvidence(config.evidenceDir(), name);
    }

    // ---------------------------------------------------------------------------------------
    // Dec 2026: keywords for the rest of the common controls (sheet "Controls", cases CTRL_nn).
    // Each one is a small method on top of a Selenium API, named after what a tester does.
    // ---------------------------------------------------------------------------------------

    /** Picks the option whose value attribute is the Test Data, in a native {@code <select>}. */
    @Keyword
    public void selectByValue(TestStep step) {
        new Select(visibleElement(step)).selectByValue(step.requiredData());
    }

    /** Picks the option at this position (0 is the first), in a native {@code <select>}. */
    @Keyword
    public void selectByIndex(TestStep step) {
        new Select(visibleElement(step)).selectByIndex(Integer.parseInt(step.requiredData().trim()));
    }

    /** Unselects the option with this text in a multi-select. */
    @Keyword
    public void deselectByVisibleText(TestStep step) {
        new Select(visibleElement(step)).deselectByVisibleText(step.requiredData());
    }

    /** Checks the selected options of a {@code <select>}, joined with ", " (e.g. "Ham, Sausages"). */
    @Keyword
    public void verifySelected(TestStep step) {
        String actual = String.join(", ", new Select(visibleElement(step)).getAllSelectedOptions().stream()
                .map(WebElement::getText).map(String::trim).toList());
        if (!actual.equals(step.requiredData())) {
            throw new AssertionError("Expected selected '" + step.requiredData() + "' in " + step.requiredBy() + " but was '" + actual + "'");
        }
    }

    /** Ticks a check box (or radio button) unless it is already ticked: safe to run twice. */
    @Keyword
    public void check(TestStep step) {
        WebElement box = waiter().until(ExpectedConditions.elementToBeClickable(step.requiredBy()));
        if (!box.isSelected()) {
            box.click();
        }
    }

    /** Unticks a check box unless it is already unticked. */
    @Keyword
    public void uncheck(TestStep step) {
        WebElement box = waiter().until(ExpectedConditions.elementToBeClickable(step.requiredBy()));
        if (box.isSelected()) {
            box.click();
        }
    }

    @Keyword
    public void verifyChecked(TestStep step) {
        waitForSelection(step, true);
    }

    @Keyword
    public void verifyNotChecked(TestStep step) {
        waitForSelection(step, false);
    }

    private void waitForSelection(TestStep step, boolean selected) {
        try {
            waiter().until(ExpectedConditions.elementSelectionStateToBe(step.requiredBy(), selected));
        } catch (org.openqa.selenium.TimeoutException e) {
            throw new AssertionError("Expected " + step.requiredBy() + (selected ? " to be ticked" : " not to be ticked"), e);
        }
    }

    /** Presses Cancel on a JavaScript confirm; when Test Data is given, checks its text first. */
    @Keyword
    public void dismissAlert(TestStep step) {
        Alert alert = waiter().until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.dismiss();
        if (step.hasData() && !text.equals(step.data())) {
            throw new AssertionError("Expected alert '" + step.data() + "' but was '" + text + "'");
        }
    }

    /** Types the Test Data into a JavaScript prompt and presses OK. */
    @Keyword
    public void typeInPrompt(TestStep step) {
        Alert alert = waiter().until(ExpectedConditions.alertIsPresent());
        alert.sendKeys(step.requiredData());
        alert.accept();
    }

    /** Switches into the frame or iframe the locator finds (for example name=frame-top). */
    @Keyword
    public void switchToFrame(TestStep step) {
        waiter().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(step.requiredBy()));
    }

    /** Leaves the current frame for the one around it. */
    @Keyword
    public void switchToParentFrame(TestStep step) {
        driver().switchTo().parentFrame();
    }

    /** Leaves every frame: back to the page itself. */
    @Keyword
    public void switchToDefaultContent(TestStep step) {
        driver().switchTo().defaultContent();
    }

    /** Waits for a window or tab the last click opened and switches to it (the newest one). */
    @Keyword
    public void switchToNewWindow(TestStep step) {
        String current = driver().getWindowHandle();
        waiter().until(d -> d.getWindowHandles().size() > 1);
        String newest = driver().getWindowHandles().stream().filter(h -> !h.equals(current)).reduce((a, b) -> b).orElseThrow();
        driver().switchTo().window(newest);
    }

    /** Closes the current window or tab and switches back to the first one. */
    @Keyword
    public void closeWindow(TestStep step) {
        driver().close();
        driver().switchTo().window(driver().getWindowHandles().iterator().next());
    }

    /** Moves the mouse over the element, for hover menus and tooltips. */
    @Keyword
    public void hover(TestStep step) {
        new Actions(driver()).moveToElement(visibleElement(step)).perform();
    }

    /** Right-clicks (context-clicks) the element. */
    @Keyword
    public void rightClick(TestStep step) {
        new Actions(driver()).contextClick(visibleElement(step)).perform();
    }

    @Keyword
    public void doubleClick(TestStep step) {
        new Actions(driver()).doubleClick(visibleElement(step)).perform();
    }

    /**
     * Drags the element in the Locator column onto the element whose locator is the Test Data
     * (for example id=droppable). Mouse-driven drag and drop, such as jQuery UI's.
     */
    @Keyword
    public void dragAndDrop(TestStep step) {
        By target = io.github.logeshlodi.keyworddriven.utils.LocatorUtils.parse(step.requiredData())
                .orElseThrow(() -> new IllegalArgumentException("Test Data must be the target's locator, " + step));
        new Actions(driver()).dragAndDrop(visibleElement(step), waiter().until(ExpectedConditions.visibilityOfElementLocated(target)))
                .perform();
    }

    /**
     * Types a file's path into an {@code <input type="file">}. Test Data is the path; a file that
     * does not exist yet is created with one line of text, so a sheet needs no binary test file.
     */
    @Keyword
    public void uploadFile(TestStep step) {
        Path file = Path.of(step.requiredData()).toAbsolutePath();
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, "Uploaded by the keyword-driven framework (" + step.testCaseId() + ").");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create " + file, e);
        }
        waiter().until(ExpectedConditions.presenceOfElementLocated(step.requiredBy())).sendKeys(file.toString());
    }

    /**
     * Presses a key by its Selenium name (TAB, ENTER, ESCAPE, ARROW_RIGHT...). With a locator the
     * key goes to that element; with NA it goes to whatever has the focus, through Actions.
     */
    @Keyword
    public void pressKey(TestStep step) {
        Keys key = Keys.valueOf(step.requiredData().trim().toUpperCase(java.util.Locale.ROOT));
        Optional<By> by = step.by();
        if (by.isPresent()) {
            waiter().until(ExpectedConditions.presenceOfElementLocated(by.get())).sendKeys(key);
        } else {
            new Actions(driver()).sendKeys(key).perform();
        }
    }

    /** Scrolls until the element is in view (Selenium 4 wheel actions). */
    @Keyword
    public void scrollToElement(TestStep step) {
        new Actions(driver()).scrollToElement(waiter().until(ExpectedConditions.presenceOfElementLocated(step.requiredBy())))
                .perform();
    }

    /** Scrolls to the bottom of the page with JavaScript. */
    @Keyword
    public void scrollToBottom(TestStep step) {
        ((JavascriptExecutor) driver()).executeScript("window.scrollTo(0, document.body.scrollHeight);"
                + "window.dispatchEvent(new Event('scroll'));");
    }

    /** Waits until the element is hidden or gone, for loading bars and removed elements. */
    @Keyword
    public void waitForInvisible(TestStep step) {
        waiter().until(ExpectedConditions.invisibilityOfElementLocated(step.requiredBy()));
    }

    /** Checks that a field's value (what is typed in it, not its text) contains the Test Data. */
    @Keyword
    public void verifyValue(TestStep step) {
        String expected = step.requiredData();
        try {
            waiter().until(d -> {
                String value = d.findElement(step.requiredBy()).getDomProperty("value");
                return value != null && value.contains(expected);
            });
        } catch (org.openqa.selenium.TimeoutException e) {
            String actual = driver().findElements(step.requiredBy()).stream().findFirst()
                    .map(field -> field.getDomProperty("value")).orElse("<no element>");
            throw new AssertionError("Expected a value containing '" + expected + "' in " + step.requiredBy() + " but was '" + actual + "'", e);
        }
    }

    /**
     * Shadow DOM: the Locator is the shadow host; Test Data is "CSS selector inside it | expected
     * text", for example {@code #my-btn | inside a Shadow DOM}. Inside a shadow root only CSS works.
     */
    @Keyword
    public void verifyTextInShadowRoot(TestStep step) {
        String[] parts = step.requiredData().split("\\|", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Test Data must be 'css selector | expected text', " + step);
        }
        String css = parts[0].trim();
        String expected = parts[1].trim();
        String actual = waiter().until(d -> {
            String text = d.findElement(step.requiredBy()).getShadowRoot().findElement(By.cssSelector(css)).getText();
            return text.contains(expected) ? text : null;
        });
        LOG.debug("Shadow root text: {}", actual);
    }

    /** Adds a cookie for the current site; Test Data is name=value. */
    @Keyword
    public void addCookie(TestStep step) {
        String[] pair = nameAndValue(step);
        driver().manage().addCookie(new Cookie(pair[0], pair[1]));
    }

    /** Checks the current site has a cookie; Test Data is name=value. */
    @Keyword
    public void verifyCookie(TestStep step) {
        String[] pair = nameAndValue(step);
        Cookie cookie = driver().manage().getCookieNamed(pair[0]);
        if (cookie == null || !cookie.getValue().equals(pair[1])) {
            throw new AssertionError("Expected cookie " + pair[0] + "=" + pair[1] + " but was " + cookie);
        }
    }

    private static String[] nameAndValue(TestStep step) {
        String[] pair = step.requiredData().split("=", 2);
        if (pair.length != 2) {
            throw new IllegalArgumentException("Test Data must be name=value, " + step);
        }
        return new String[] {pair[0].trim(), pair[1].trim()};
    }

    private WebElement visibleElement(TestStep step) {
        return waiter().until(ExpectedConditions.visibilityOfElementLocated(step.requiredBy()));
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

    /**
     * Saves a screenshot and the page source when a browser is open. Called by the runner when a
     * case fails, so the failure can be understood without running it again.
     */
    public List<Path> saveEvidence(Path directory, String name) {
        if (driver == null) {
            return List.of();
        }
        String safeName = name.replaceAll("[^A-Za-z0-9._-]", "_");
        List<Path> saved = new ArrayList<>();
        try {
            Files.createDirectories(directory);
            if (driver instanceof TakesScreenshot camera) {
                Path png = directory.resolve(safeName + ".png");
                Files.copy(camera.getScreenshotAs(OutputType.FILE).toPath(), png, StandardCopyOption.REPLACE_EXISTING);
                saved.add(png);
            }
            Path html = directory.resolve(safeName + ".html");
            Files.writeString(html, Optional.ofNullable(driver.getPageSource()).orElse(""), StandardCharsets.UTF_8);
            saved.add(html);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save evidence to " + directory, e);
        } catch (WebDriverException e) {
            LOG.warn("Could not capture evidence: {}", e.getMessage());
        }
        return saved;
    }

    /** Writes a value as an XPath string literal, even when it contains quotes. */
    static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        return "concat('" + value.replace("'", "', \"'\", '") + "')";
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
