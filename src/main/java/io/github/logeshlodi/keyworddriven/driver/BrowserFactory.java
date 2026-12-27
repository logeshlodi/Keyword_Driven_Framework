package io.github.logeshlodi.keyworddriven.driver;

import java.net.URL;
import java.util.Optional;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Factory pattern: the one place that knows how to start each browser.
 *
 * <p>Why: the first version built drivers inside the openBrowser keyword and kept a commented
 * WebDriverManager block. Since Selenium 4.6, Selenium Manager finds or downloads the right
 * driver by itself, so {@code new ChromeDriver(options)} is enough. The options carry headless
 * mode and window size, and a remote URL sends the same options to Selenium Grid or a cloud
 * provider.
 */
public final class BrowserFactory {

    private static final Dimension HEADLESS_SIZE = new Dimension(1920, 1080);

    private BrowserFactory() {
    }

    public static WebDriver create(BrowserType type, boolean headless, Optional<URL> remoteUrl) {
        Capabilities options = options(type, headless);
        WebDriver driver = remoteUrl.<WebDriver>map(url -> new RemoteWebDriver(url, options))
                .orElseGet(() -> local(type, options));
        if (headless) {
            driver.manage().window().setSize(HEADLESS_SIZE); // maximize() has no screen to fill
        } else {
            driver.manage().window().maximize();
        }
        return driver;
    }

    public static Capabilities options(BrowserType type, boolean headless) {
        return switch (type) {
            case CHROME -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }
                yield options;
            }
            case EDGE -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }
                yield options;
            }
            case FIREFOX -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                yield options;
            }
        };
    }

    private static WebDriver local(BrowserType type, Capabilities options) {
        return switch (type) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
        };
    }
}
