package com.lcs.account.signin.response;

import org.jspecify.annotations.Nullable;

/**
 * A browser just signed in. {@code next} is the authorization request it was on its way to, on the account's origin
 * (the app it came from gets its code there); null when it came to the account directly.
 */
public record SignInResponse(@Nullable String next) {}
