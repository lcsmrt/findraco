package com.lcs.account.password.controller;

import com.lcs.account.shared.web.ApiRoutes;

public final class PasswordRoutes {

    public static final String FORGOT = ApiRoutes.BASE + "/forgot-password";
    public static final String RESET = ApiRoutes.BASE + "/reset-password";
    public static final String RESET_VALIDATE = RESET + "/validate";
    public static final String PASSWORD = ApiRoutes.BASE + "/password";

    private PasswordRoutes() {}
}
