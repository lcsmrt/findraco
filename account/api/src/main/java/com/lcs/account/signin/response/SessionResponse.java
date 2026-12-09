package com.lcs.account.signin.response;

import org.jspecify.annotations.Nullable;

/**
 * This browser's account session: the CSRF token every state change sends in the {@code X-CSRF-TOKEN} header, and the
 * signed-in user, null when nobody is signed in.
 */
public record SessionResponse(String csrfToken, @Nullable UserResponse user) {}
