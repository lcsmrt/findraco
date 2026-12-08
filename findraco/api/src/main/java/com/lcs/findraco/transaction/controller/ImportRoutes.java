package com.lcs.findraco.transaction.controller;

import com.lcs.findraco.shared.web.ApiRoutes;

public final class ImportRoutes {
    public static final String IMPORTS = ApiRoutes.PLAN + "/{planId}/imports";

    public static final String DRAFT = IMPORTS + "/draft";

    private ImportRoutes() {}
}
