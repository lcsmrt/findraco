package com.lcs.findraco;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.findraco.auth.config.CorsProperties;
import com.lcs.findraco.plan.config.PlanPurgeProperties;
import com.lcs.findraco.shared.config.AppProperties;
import com.lcs.findraco.shared.config.OAuthProperties;
import com.lcs.findraco.shared.ratelimit.RateLimitProperties;
import com.lcs.findraco.shared.ratelimit.RateLimitRule;
import com.lcs.findraco.transaction.config.ImportProperties;
import com.lcs.findraco.transaction.config.SeriesProperties;
import com.lcs.findraco.transaction.config.TransactionTrashProperties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

/** Every {@code app.*} record refuses to start the application on a missing or out-of-range value. */
class ConfigurationPropertiesTest {

    /** The loader of {@code findraco/api/.env} is a fixed {@code spring.config.import}, never a configurable filename. */
    @Test
    void noConfigurationFileSetsTheDotenvFilename() throws IOException {
        List<Path> files;
        try (Stream<Path> found = Files.walk(Path.of("src"))) {
            files = found.filter(path -> path.getFileName().toString().matches("application.*\\.(properties|ya?ml)"))
                    .toList();
        }

        assertThat(files).isNotEmpty();
        for (Path file : files) {
            assertThat(Files.readString(file))
                    .as(file.toString())
                    .doesNotContainPattern("(?m)^\\s*(spring\\.)?dotenv[.:]");
        }
    }

    private static final Map<String, String> VALID = Map.of(
            "app.url", "http://localhost:5173",
            "app.version", "1.0.0",
            "app.cors.allowed-origins", "http://localhost:5173,https://findraco.app");

    private static final Map<String, String> VALID_RATE_LIMITS = Map.ofEntries(
            Map.entry("app.series.horizon-months", "12"),
            Map.entry("app.series.top-up-cron", "0 30 3 * * *"),
            Map.entry("app.plans.purge-cron", "0 0 4 * * *"),
            Map.entry("app.transactions.trash-purge-cron", "0 15 4 * * *"),
            Map.entry("app.import.max-bytes", "1048576"),
            Map.entry("app.import.max-rows", "5000"),
            Map.entry("app.import.max-errors", "50"),
            Map.entry("app.import.draft-expiry-cron", "0 45 4 * * *"),
            Map.entry("app.rate-limit.import-user.capacity", "10"),
            Map.entry("app.rate-limit.import-user.period", "PT1H"),
            Map.entry("app.rate-limit.mcp-user.capacity", "60"),
            Map.entry("app.rate-limit.mcp-user.period", "PT1M"),
            Map.entry("app.oauth.resources.findraco.uri", "https://findraco.app/mcp"));

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties({
        AppProperties.class,
        CorsProperties.class,
        RateLimitProperties.class,
        ImportProperties.class,
        SeriesProperties.class,
        PlanPurgeProperties.class,
        TransactionTrashProperties.class,
        OAuthProperties.class
    })
    static class AllProperties {}

    /** The shipped defaults, not the test fixtures above: Claude's 60 calls per minute per user. */
    @Test
    void mcpRateLimitDefaultIsSixtyPerMinute() throws IOException {
        Properties shipped = PropertiesLoaderUtils.loadProperties(
                new FileSystemResource("src/main/resources/application.properties"));

        RateLimitRule rule = new Binder(new MapConfigurationPropertySource(shipped))
                .bind("app.rate-limit.mcp-user", RateLimitRule.class)
                .get();

        assertThat(rule.capacity()).isEqualTo(60);
        assertThat(rule.period()).isEqualTo(Duration.ofMinutes(1));
    }

    @Test
    void validValuesBindIntoEveryRecord() {
        runWith(Map.of()).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(OAuthProperties.class).mcpResource().toString())
                    .isEqualTo("https://findraco.app/mcp");
            assertThat(context.getBean(CorsProperties.class).allowedOrigins())
                    .isEqualTo(List.of("http://localhost:5173", "https://findraco.app"));
            assertThat(context.getBean(AppProperties.class).url()).isEqualTo("http://localhost:5173");
        });
    }

    @Test
    void emptyAllowedOriginsFailStartup() {
        assertStartupFailsOn(Map.of("app.cors.allowed-origins", ""), "app.cors", "allowedOrigins");
    }

    @Test
    void missingAppUrlFailsStartup() {
        assertStartupFailsOn(Map.of("app.url", ""), "app", "url");
    }

    @Test
    void zeroSeriesHorizonFailsStartup() {
        assertStartupFailsOn(Map.of("app.series.horizon-months", "0"), "app.series", "horizonMonths");
    }

    @Test
    void blankSeriesCronFailsStartup() {
        assertStartupFailsOn(Map.of("app.series.top-up-cron", ""), "app.series", "topUpCron");
    }

    @Test
    void blankPlanPurgeCronFailsStartup() {
        assertStartupFailsOn(Map.of("app.plans.purge-cron", ""), "app.plans", "purgeCron");
    }

    @Test
    void blankTrashPurgeCronFailsStartup() {
        assertStartupFailsOn(Map.of("app.transactions.trash-purge-cron", ""), "app.transactions", "trashPurgeCron");
    }

    @Test
    void blankDraftExpiryCronFailsStartup() {
        assertStartupFailsOn(Map.of("app.import.draft-expiry-cron", ""), "app.import", "draftExpiryCron");
    }

    @Test
    void zeroImportRowBoundFailsStartup() {
        assertStartupFailsOn(Map.of("app.import.max-rows", "0"), "app.import", "maxRows");
    }

    @Test
    void zeroRateLimitCapacityFailsStartup() {
        assertStartupFailsOn(Map.of("app.rate-limit.mcp-user.capacity", "0"), "app.rate-limit", "mcpUser.capacity");
    }

    @Test
    void mcpResourceIsRequired() {
        runWithout("app.oauth.resources.findraco.uri")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void missingRateLimitRuleFailsStartup() {
        runWithout("app.rate-limit.import-user.capacity", "app.rate-limit.import-user.period")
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
        properties.putAll(VALID_RATE_LIMITS);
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
        properties.putAll(VALID_RATE_LIMITS);
        properties.putAll(overrides);
        String[] pairs = properties.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .toArray(String[]::new);

        return new ApplicationContextRunner()
                .withUserConfiguration(AllProperties.class)
                .withPropertyValues(pairs);
    }
}
