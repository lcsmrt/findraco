package com.lcs.daruma.shared.security;

import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Resolves {@link CurrentPlayer} from the web's session: the player is the account (its issuer) and the account's id
 * of the user, the subject its ID token named at the sign-in.
 */
public class CurrentPlayerArgumentResolver implements HandlerMethodArgumentResolver {

    private final String accountIssuer;

    public CurrentPlayerArgumentResolver(String accountIssuer) {
        this.accountIssuer = accountIssuer;
    }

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
        if (SecurityContextHolder.getContext().getAuthentication() instanceof OAuth2AuthenticationToken session) {
            return new PlayerRef(accountIssuer, session.getName());
        }
        throw new IllegalStateException("A Daruma endpoint ran without a signed-in session.");
    }

    /**
     * The player a verified connector token names (the MCP endpoint); a token without issuer or subject never passed
     * the chain's validators.
     */
    public static PlayerRef of(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken token
                && token.getToken().getSubject() != null
                && token.getToken().getClaimAsString("iss") != null) {
            return new PlayerRef(
                    token.getToken().getClaimAsString("iss"), token.getToken().getSubject());
        }
        throw new IllegalStateException("A Daruma tool ran without a verified bearer token.");
    }
}
