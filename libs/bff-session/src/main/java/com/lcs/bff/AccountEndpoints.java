package com.lcs.bff;

/** The account's endpoints, fixed by its configuration: nothing is discovered at startup, so an app starts while the
 * account is down. */
final class AccountEndpoints {

    static final String AUTHORIZE = "/oauth2/authorize";
    static final String TOKEN = "/oauth2/token";
    static final String JWKS = "/oauth2/jwks";
    static final String LOGOUT = "/connect/logout";

    private AccountEndpoints() {}
}
