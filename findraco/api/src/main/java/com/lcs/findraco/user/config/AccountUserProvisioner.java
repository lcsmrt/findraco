package com.lcs.findraco.user.config;

import com.lcs.bff.AccountIdentity;
import com.lcs.bff.LocalUserProvisioner;
import com.lcs.findraco.user.model.Language;
import com.lcs.findraco.user.service.UserService;
import java.util.Objects;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * At each sign-in through the account, the user's local row by the account's id: the plans of an existing user stay
 * theirs, and a new one gets the first plan, named in the browser's language as a sign-up did.
 */
@Component
public class AccountUserProvisioner implements LocalUserProvisioner {

    private final UserService userService;

    public AccountUserProvisioner(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void provision(AccountIdentity identity) {
        userService.provision(
                Long.parseLong(identity.subject()),
                Objects.requireNonNull(identity.email(), "The account's ID token names no e-mail."),
                Objects.requireNonNullElse(identity.name(), identity.email()),
                browserLanguage());
    }

    private static Language browserLanguage() {
        return RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes
                ? Language.fromAcceptLanguage(attributes.getRequest().getHeader(HttpHeaders.ACCEPT_LANGUAGE))
                        .orElse(Language.EN)
                : Language.EN;
    }
}
