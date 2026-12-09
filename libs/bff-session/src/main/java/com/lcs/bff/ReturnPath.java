package com.lcs.bff;

import org.jspecify.annotations.Nullable;

/**
 * Where the user goes back to after signing in: only a path on the app's own origin. Anything a browser could read as
 * another host - {@code //host}, {@code /\host} (browsers turn {@code \} into {@code /}), a scheme, an absolute URL,
 * or a control character (browsers drop tabs and line breaks, so {@code /\t/host} becomes {@code //host}) - falls
 * back to the app's home.
 */
public final class ReturnPath {

    public static final String HOME = "/";
    private static final int MAX_LENGTH = 2048;

    private ReturnPath() {}

    public static String of(@Nullable String requested) {
        if (requested == null
                || requested.isEmpty()
                || requested.length() > MAX_LENGTH
                || requested.charAt(0) != '/'
                || requested.startsWith("//")
                || requested.indexOf('\\') >= 0) {
            return HOME;
        }
        for (int i = 0; i < requested.length(); i++) {
            char c = requested.charAt(i);
            if (c < 0x20 || c == 0x7f) {
                return HOME;
            }
        }
        return requested;
    }
}
