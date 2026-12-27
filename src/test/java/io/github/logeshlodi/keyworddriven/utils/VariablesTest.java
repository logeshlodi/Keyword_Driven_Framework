package io.github.logeshlodi.keyworddriven.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;

class VariablesTest {

    private final Variables variables = new Variables(Map.of("baseUrl", "http://127.0.0.1:9000"),
            name -> name.equals("KDF_PASSWORD") ? "s3cret$1" : null);

    @Test
    void replacesRunValuesAndEnvironmentVariables() {
        assertThat(variables.resolve("${baseUrl}/login.html")).isEqualTo("http://127.0.0.1:9000/login.html");
        assertThat(variables.resolve("${env:KDF_PASSWORD}")).isEqualTo("s3cret$1"); // $ kept literally
        assertThat(variables.resolve("plain text")).isEqualTo("plain text");
    }

    @Test
    void unknownPlaceholderIsAnError() {
        assertThatThrownBy(() -> variables.resolve("${env:MISSING}")).hasMessageContaining("No value for ${env:MISSING}");
        assertThatThrownBy(() -> variables.resolve("${nope}")).hasMessageContaining("No value for ${nope}");
    }

    @Test
    void resolvesLocatorAndDataOfAStep() {
        TestStep step = new TestStep(3, "PRAC_01", "Login", "Go", "NA", "gotoURL", "${baseUrl}/login.html");

        TestStep resolved = variables.resolve(step);

        assertThat(resolved.data()).isEqualTo("http://127.0.0.1:9000/login.html");
        assertThat(resolved.keyword()).isEqualTo("gotoURL");
        assertThat(resolved.rowNumber()).isEqualTo(3);
    }
}
