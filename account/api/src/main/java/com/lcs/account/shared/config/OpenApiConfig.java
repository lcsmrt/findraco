package com.lcs.account.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** The account API's document; the OAuth and OpenID endpoints are described by the provider's own metadata. */
@Configuration
public class OpenApiConfig {

    private final AppProperties appProperties;

    public OpenApiConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("account API")
                        .version(appProperties.version())
                        .description("The central account: sign-in, sign-up and password management.")
                        .license(new License().name("MIT License").url("https://opensource.org/licenses/MIT")));
    }
}
