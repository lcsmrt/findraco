package com.lcs.account.user.service;

import com.lcs.account.user.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * The credentials of a sign-in, found by e-mail. The signed-in name is the user id as text: it is the subject of the
 * tokens and the principal name grants and sessions are found by, so it carries no e-mail.
 */
@Service
public class AccountUserDetailsService implements UserDetailsService, UserDetailsPasswordService {

    private final UserService users;

    public AccountUserDetailsService(UserService users) {
        this.users = users;
    }

    /**
     * Spring Security's own {@link UsernameNotFoundException}, which the authentication provider turns into the same
     * bad-credentials answer as a wrong password, so the answer never says whether the e-mail exists.
     */
    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = users.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found."));
        return org.springframework.security.core.userdetails.User.withUsername(user.subject())
                .password(user.passwordHash())
                .build();
    }

    /** Called after a sign-in whose stored hash is older than the current encoder. */
    @Override
    public UserDetails updatePassword(UserDetails user, String newPassword) {
        users.replacePasswordHash(Long.parseLong(user.getUsername()), newPassword);
        return org.springframework.security.core.userdetails.User.withUserDetails(user)
                .password(newPassword)
                .build();
    }
}
