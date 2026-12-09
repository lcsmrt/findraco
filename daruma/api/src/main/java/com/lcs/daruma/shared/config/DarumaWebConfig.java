package com.lcs.daruma.shared.config;

import com.lcs.bff.BffProperties;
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

    private final BffProperties bff;

    public DarumaWebConfig(BffProperties bff) {
        this.bff = bff;
    }

    static {
        // The player comes from the session; it is no request parameter.
        SpringDocUtils.getConfig().addAnnotationsToIgnore(CurrentPlayer.class);
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new CurrentPlayerArgumentResolver(bff.account().issuer().toString()));
    }
}
