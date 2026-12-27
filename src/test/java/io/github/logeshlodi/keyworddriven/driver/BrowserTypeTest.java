package io.github.logeshlodi.keyworddriven.driver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

class BrowserTypeTest {

    @ParameterizedTest
    @CsvSource({"chrome,CHROME", " Firefox ,FIREFOX", "ff,FIREFOX", "edge,EDGE", "MicrosoftEdge,EDGE"})
    void readsTheNamesPeopleType(String name, BrowserType expected) {
        assertThat(BrowserType.from(name)).isEqualTo(expected);
    }

    @Test
    void unknownBrowserListsTheChoices() {
        assertThatThrownBy(() -> BrowserType.from("opera")).hasMessageContaining("[chrome, firefox, edge]");
    }

    @Test
    void headlessOptionsAreSet() {
        ChromeOptions chrome = (ChromeOptions) BrowserFactory.options(BrowserType.CHROME, true);
        FirefoxOptions firefox = (FirefoxOptions) BrowserFactory.options(BrowserType.FIREFOX, true);

        assertThat(chrome.asMap().toString()).contains("--headless=new");
        assertThat(firefox.asMap().toString()).contains("-headless");
        assertThat(BrowserFactory.options(BrowserType.CHROME, false).asMap().toString()).doesNotContain("headless");
    }
}
