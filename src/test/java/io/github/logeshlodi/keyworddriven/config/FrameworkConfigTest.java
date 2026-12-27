package io.github.logeshlodi.keyworddriven.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.keyworddriven.constants.Constants;

class FrameworkConfigTest {

    @Test
    void systemPropertyBeatsEnvironmentBeatsFile() {
        Properties file = new Properties();
        file.setProperty(FrameworkConfig.BROWSER, "firefox");

        assertThat(FrameworkConfig.of(Map.of(), Map.of(), file).browserOverride()).contains("firefox");
        assertThat(FrameworkConfig.of(Map.of(), Map.of("KDF_BROWSER", "edge"), file).browserOverride())
                .contains("edge");
        assertThat(FrameworkConfig.of(Map.of("kdf.browser", "chrome"), Map.of("KDF_BROWSER", "edge"), file)
                .browserOverride()).contains("chrome");
    }

    @Test
    void blankValuesFallThroughToDefaults() {
        Properties file = new Properties();
        file.setProperty(FrameworkConfig.BROWSER, "  ");
        FrameworkConfig config = FrameworkConfig.of(Map.of(), Map.of(), file);

        assertThat(config.browserOverride()).isEmpty();
        assertThat(config.headless()).isFalse();
        assertThat(config.timeout()).isEqualTo(Duration.ofSeconds(10));
        assertThat(config.remoteUrl()).isEmpty();
        assertThat(config.workbook()).isEqualTo(Constants.DEFAULT_WORKBOOK);
        assertThat(config.tags()).isEmpty();
        assertThat(config.testCaseIds()).isEmpty();
        assertThat(config.evidenceDir()).isEqualTo(Path.of("target", "evidence"));
    }

    @Test
    void readsTypedValues() {
        FrameworkConfig config = FrameworkConfig.of(Map.of(
                "kdf.headless", "true",
                "kdf.timeoutSeconds", "25",
                "kdf.remoteUrl", "http://localhost:4444",
                "kdf.workbook", "data/other.xlsx",
                "kdf.tags", " Smoke, regression ,",
                "kdf.testCase", "PRAC_01"), Map.of(), new Properties());

        assertThat(config.headless()).isTrue();
        assertThat(config.timeout()).isEqualTo(Duration.ofSeconds(25));
        assertThat(config.remoteUrl()).map(Object::toString).contains("http://localhost:4444");
        assertThat(config.workbook()).isEqualTo(Path.of("data", "other.xlsx"));
        assertThat(config.tags()).containsExactlyInAnyOrder("smoke", "regression");
        assertThat(config.testCaseIds()).containsExactly("prac_01");
    }

    @Test
    void badRemoteUrlIsExplained() {
        FrameworkConfig config = FrameworkConfig.of(Map.of("kdf.remoteUrl", "not a url"), Map.of(), new Properties());

        assertThatThrownBy(config::remoteUrl).hasMessageContaining("kdf.remoteUrl is not a valid URL");
    }

    @Test
    void bundledPropertiesFileLoads() {
        assertThat(FrameworkConfig.load().workbook()).exists();
    }
}
