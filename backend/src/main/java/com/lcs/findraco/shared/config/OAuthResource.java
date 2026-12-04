package com.lcs.findraco.shared.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.Set;

/**
 * A resource the authorization server issues tokens for: its canonical URL (the {@code aud} of its tokens, RFC 8707)
 * and the only scopes a token for it may carry.
 */
public record OAuthResource(@NotNull URI uri, @NotEmpty Set<@NotBlank String> scopes) {}
