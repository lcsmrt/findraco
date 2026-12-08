package com.lcs.daruma.shared.config;

import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.CurrentPlayerArgumentResolver;
import java.util.List;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registers the resolver of {@link CurrentPlayer}. */
@Configuration
public class DarumaWebConfig implements WebMvcConfigurer {

    static {
        // The player comes from the token; it is no request parameter.
        SpringDocUtils.getConfig().addAnnotationsToIgnore(CurrentPlayer.class);
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new CurrentPlayerArgumentResolver());
    }
}
