package com.lcs.account.shared.web;

import com.lcs.account.shared.security.CurrentUser;
import java.util.List;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registers the resolvers every feature may use. */
@Configuration
public class SharedWebConfig implements WebMvcConfigurer {

    static {
        // The address comes from the connection and the user from the session; neither is a request parameter.
        SpringDocUtils.getConfig().addAnnotationsToIgnore(ClientIp.class, CurrentUser.class);
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new ClientIpArgumentResolver());
        resolvers.add(new CurrentUserArgumentResolver());
    }
}
