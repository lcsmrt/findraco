package com.lcs.daruma;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.mcp.config.DarumaMcpProperties;
import com.lcs.daruma.shared.config.DarumaAuthProperties;
import com.lcs.daruma.shared.config.DarumaDataSourceProperties;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

/** Every {@code app.*} record of Daruma refuses to start the application on a missing or out-of-range value. */
class DarumaConfigurationPropertiesTest {

    private static final Map<String, String> VALID = Map.ofEntries(
            Map.entry("app.oauth.issuer", "https://findraco.app"),
            Map.entry("app.oauth.jwks-uri", "https://findraco.app/oauth2/jwks"),
            Map.entry("app.oauth.resources.daruma-mcp.uri", "https://daruma.app/mcp"),
            Map.entry("app.oauth.daruma-api-audience", "https://daruma.app/api"),
            Map.entry("app.daruma.datasource.username", "daruma"),
            Map.entry("app.daruma.datasource.password", "secret"),
            Map.entry("app.daruma.datasource.pool-max-size", "3"),
            Map.entry("app.daruma.mcp.rate-limit-capacity", "60"),
            Map.entry("app.daruma.mcp.rate-limit-period", "PT1M"));

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties({
        DarumaDataSourceProperties.class,
        DarumaAuthProperties.class,
        DarumaMcpProperties.class
    })
    static class AllProperties {}

    @Test
    void darumaDatabaseRoleIsRequired() {
        runWithout("app.daruma.datasource.username").run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure())
                    .rootCause()
                    .isInstanceOf(BindValidationException.class)
                    .hasMessageContaining("on field 'username'");
        });
    }

    @Test
    void darumaPoolSizeIsBounded() {
        assertStartupFailsOn(
                Map.of("app.daruma.datasource.pool-max-size", "0"), "app.daruma.datasource", "poolMaxSize");
    }

    @Test
    void darumaReadsItsIssuerAudienceAndMcpResourceFromTheOauthKeys() {
        runWith(Map.of()).run(context -> {
            DarumaAuthProperties properties = context.getBean(DarumaAuthProperties.class);
            assertThat(properties.issuer().toString()).isEqualTo("https://findraco.app");
            assertThat(properties.jwksUri().toString()).isEqualTo("https://findraco.app/oauth2/jwks");
            assertThat(properties.darumaApiAudience().toString()).isEqualTo("https://daruma.app/api");
            assertThat(properties.mcpResource().toString()).isEqualTo("https://daruma.app/mcp");
        });
    }

    @Test
    void darumaToolRateLimitDefaultIsSixtyPerMinute() throws IOException {
        Properties shipped = PropertiesLoaderUtils.loadProperties(
                new FileSystemResource("src/main/resources/application.properties"));

        DarumaMcpProperties properties = new Binder(new MapConfigurationPropertySource(shipped))
                .bind("app.daruma.mcp", DarumaMcpProperties.class)
                .get();

        assertThat(properties.rateLimitCapacity()).isEqualTo(60);
        assertThat(properties.rateLimitPeriod()).isEqualTo(Duration.ofMinutes(1));
    }

    @Test
    void darumaToolRateLimitIsBounded() {
        assertStartupFailsOn(Map.of("app.daruma.mcp.rate-limit-capacity", "0"), "app.daruma.mcp", "rateLimitCapacity");
    }

    @Test
    void darumaMcpResourceMustBeConfigured() {
        runWithout("app.oauth.resources.daruma-mcp.uri", "app.oauth.resources.daruma-mcp.scopes")
                .run(context -> assertThat(context).hasFailed());
    }

    private static void assertStartupFailsOn(Map<String, String> overrides, String prefix, String field) {
        runWith(overrides).run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure())
                    .rootCause()
                    .isInstanceOfSatisfying(
                            BindValidationException.class,
                            failure -> assertThat(failure.getValidationErrors()
                                            .getName()
                                            .toString())
                                    .isEqualTo(prefix))
                    .hasMessageContaining("on field '" + field + "'");
        });
    }

    private static ApplicationContextRunner runWithout(String... keys) {
        Map<String, String> properties = new TreeMap<>(VALID);
        for (String key : keys) {
            properties.remove(key);
        }
        return new ApplicationContextRunner()
                .withUserConfiguration(AllProperties.class)
                .withPropertyValues(properties.entrySet().stream()
                        .map(entry -> entry.getKey() + "=" + entry.getValue())
                        .toArray(String[]::new));
    }

    private static ApplicationContextRunner runWith(Map<String, String> overrides) {
        Map<String, String> properties = new TreeMap<>(VALID);
        properties.putAll(overrides);
        return new ApplicationContextRunner()
                .withUserConfiguration(AllProperties.class)
                .withPropertyValues(properties.entrySet().stream()
                        .map(entry -> entry.getKey() + "=" + entry.getValue())
                        .toArray(String[]::new));
    }
}
