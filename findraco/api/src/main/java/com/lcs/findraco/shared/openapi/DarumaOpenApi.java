package com.lcs.findraco.shared.openapi;

import java.util.Arrays;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Daruma's endpoints and the Daruma sign-in are their own API document ({@code /v3/api-docs/daruma}, snapshot {@code
 * findraco/api/daruma-openapi.json}), and findraco's document does not list them. The exclusion is a plain customizer, not
 * {@code springdoc.paths-to-exclude}: plain customizer beans apply to the default document only, while the property
 * is global and would empty the Daruma group too.
 */
@Configuration(proxyBeanMethods = false)
public class DarumaOpenApi {

    static final String[] PATHS = {"/api/daruma/", "/api/account/"};

    @Bean
    public GroupedOpenApi darumaApi() {
        return GroupedOpenApi.builder()
                .group("daruma")
                .pathsToMatch("/api/daruma/**", "/api/account/**")
                .build();
    }

    /** Drops a Daruma handler (and the schemas only it uses) from findraco's document. */
    @Bean
    public OperationCustomizer findracoDocumentWithoutDarumaOperations() {
        return (operation, handlerMethod) -> {
            RequestMapping onMethod =
                    AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), RequestMapping.class);
            RequestMapping onType =
                    AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getBeanType(), RequestMapping.class);
            boolean daruma = isDarumaPath(onType) || isDarumaPath(onMethod);
            return daruma ? null : operation;
        };
    }

    /** A path whose every operation was dropped is left behind as an empty item; findraco's document has none. */
    @Bean
    public OpenApiCustomizer findracoDocumentWithoutEmptyPaths() {
        return openApi -> openApi.getPaths()
                .values()
                .removeIf(item -> item.readOperations().isEmpty());
    }

    private static boolean isDarumaPath(RequestMapping mapping) {
        return mapping != null
                && Arrays.stream(mapping.path())
                        .anyMatch(path -> Arrays.stream(PATHS).anyMatch(path::startsWith));
    }
}
