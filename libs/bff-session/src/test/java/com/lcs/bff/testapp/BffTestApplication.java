package com.lcs.bff.testapp;

import com.lcs.bff.AccountIdentity;
import com.lcs.bff.BffSession;
import com.lcs.bff.LocalUserProvisioner;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** An app on the BFF, the smallest one: every route needs the session, and its sign-ins are recorded. */
@SpringBootApplication
public class BffTestApplication {

    /** The identities the app was asked to provision, in order. */
    public static final List<AccountIdentity> PROVISIONED = new CopyOnWriteArrayList<>();

    @Bean
    SecurityFilterChain appChain(HttpSecurity http, BffSession bff) {
        return bff.configure(http)
                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
                .build();
    }

    @Bean
    LocalUserProvisioner recordingProvisioner() {
        return PROVISIONED::add;
    }

    @Bean
    MutableClock clock() {
        return new MutableClock();
    }

    @RestController
    static class MeController {

        @GetMapping("/api/test/me")
        Map<String, String> me(Authentication authentication) {
            return Map.of("subject", authentication.getName());
        }

        @PostMapping("/api/test/echo")
        Map<String, String> echo() {
            return Map.of("ok", "true");
        }
    }
}
