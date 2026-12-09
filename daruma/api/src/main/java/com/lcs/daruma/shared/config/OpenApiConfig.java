package com.lcs.daruma.shared.config;

import com.lcs.bff.BffRoutes;
import io.swagger.v3.core.jackson.ModelResolver;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    private static final String SESSION_SCHEME = "sessionCookie";
    private static final String CSRF_SCHEME = "csrfHeader";

    static {
        // Every enum becomes a named schema, so generated clients get one type per enum.
        ModelResolver.enumsAsRef = true;
    }

    @Bean
    public OpenAPI customOpenAPI(AppProperties appProperties) {
        return new OpenAPI()
                .info(new Info()
                        .title("findraco API")
                        .version(appProperties.version())
                        .description("API for personal finance management.")
                        .contact(new Contact().name("Lucas Martins").email("lucas.mrt.dev@gmail.com"))
                        .license(new License().name("MIT License").url("https://opensource.org/licenses/MIT")))
                // The web's session from a sign-in through the account (GET /api/daruma/sign-in); a state change also
                // sends the session's CSRF token (GET /api/daruma/session).
                .addSecurityItem(
                        new SecurityRequirement().addList(SESSION_SCHEME).addList(CSRF_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(
                                SESSION_SCHEME,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.COOKIE)
                                        .name(new BffRoutes("daruma").cookie()))
                        .addSecuritySchemes(
                                CSRF_SCHEME,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("X-CSRF-TOKEN")))
                .tags(List.of(
                        new Tag().name("Authentication").description("Login and token issuance."),
                        new Tag()
                                .name("Users")
                                .description("The account resource: register, read, and update the current user."),
                        new Tag()
                                .name("Plans")
                                .description(
                                        "Plans and their membership: create, rename, delete, members, roles, ownership."),
                        new Tag()
                                .name("Invitations")
                                .description("Manage a plan's invitations (owner), or preview/accept one by token."),
                        new Tag()
                                .name("Transactions")
                                .description("Plan-scoped transactions, including recurring series and CSV import."),
                        new Tag().name("Categories").description("Plan-scoped transaction categories."),
                        new Tag().name("Dashboard").description("Plan-scoped financial summary and breakdowns.")));
    }
}
