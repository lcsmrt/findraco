package com.lcs.account.signin.controller;

import com.lcs.account.shared.web.ApiRoutes;

public final class SignInRoutes {

    public static final String SESSION = ApiRoutes.BASE + "/session";
    public static final String SIGN_IN = ApiRoutes.BASE + "/sign-in";
    public static final String SIGN_UP = ApiRoutes.BASE + "/sign-up";
    public static final String ME = ApiRoutes.BASE + "/me";

    private SignInRoutes() {}
}
