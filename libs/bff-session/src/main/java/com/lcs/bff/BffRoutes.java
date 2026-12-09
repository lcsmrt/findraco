package com.lcs.bff;

import java.util.Locale;

/** Where the BFF answers, for one app. The callback and back-channel paths are the ones the account registers. */
public record BffRoutes(String app) {

    public static final String REGISTRATION_ID = "account";
    public static final String CALLBACK = "/login/oauth2/code/" + REGISTRATION_ID;
    public static final String BACK_CHANNEL_LOGOUT = "/logout/connect/back-channel/" + REGISTRATION_ID;

    public String signIn() {
        return "/api/" + app + "/sign-in";
    }

    public String session() {
        return "/api/" + app + "/session";
    }

    public String signOut() {
        return "/api/" + app + "/sign-out";
    }

    /** {@code __Host-}: Secure, no Domain, path {@code /}, so a sibling subdomain can neither plant nor overwrite it. */
    public String cookie() {
        return "__Host-" + app.toUpperCase(Locale.ROOT) + "SESSION";
    }
}
