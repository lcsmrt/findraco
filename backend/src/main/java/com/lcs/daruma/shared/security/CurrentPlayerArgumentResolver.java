package com.lcs.daruma.shared.security;

import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/** Resolves {@link CurrentPlayer} from the bearer token the Daruma chain already verified. */
public class CurrentPlayerArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentPlayer.class)
                && PlayerRef.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory) {
        return of(SecurityContextHolder.getContext().getAuthentication());
    }

    /** The player a verified token names; a token without issuer or subject never passed the chain's validators. */
    public static PlayerRef of(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken token
                && token.getToken().getSubject() != null
                && token.getToken().getClaimAsString("iss") != null) {
            return new PlayerRef(
                    token.getToken().getClaimAsString("iss"), token.getToken().getSubject());
        }
        throw new IllegalStateException("A Daruma endpoint ran without a verified bearer token.");
    }
}
