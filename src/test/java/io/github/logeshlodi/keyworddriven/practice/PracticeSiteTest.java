package io.github.logeshlodi.keyworddriven.practice;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Checks the practice site's server without a browser. */
class PracticeSiteTest {

    private static PracticeSite site;
    private static final HttpClient CLIENT = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();

    @BeforeAll
    static void start() {
        site = PracticeSite.start();
    }

    @AfterAll
    static void stop() {
        site.close();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/login.html", "/dashboard.html", "/directory.html", "/style.css"})
    void servesEveryPage(String path) throws Exception {
        HttpResponse<String> response = get(path);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isNotBlank();
    }

    @Test
    void loginPageHasTheFieldsTheSheetUses() throws Exception {
        String page = get("/login.html").body();

        assertThat(page).contains("name=\"username\"", "name=\"password\"", "type=\"submit\"",
                "<title>Practice HRM - Login</title>");
        assertThat(get("/login.html").headers().firstValue("Content-Type")).hasValueSatisfying(
                type -> assertThat(type).startsWith("text/html"));
    }

    @Test
    void unknownPagesAre404AndPathTricksAreRejected() throws Exception {
        assertThat(get("/missing.html").statusCode()).isEqualTo(404);
        assertThat(get("/../kdf.properties").statusCode()).isIn(400, 404);
    }

    @Test
    void listensOnLoopbackOnly() {
        assertThat(site.baseUrl()).startsWith("http://127.0.0.1:");
    }

    private static HttpResponse<String> get(String path) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(site.baseUrl() + path)).build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
