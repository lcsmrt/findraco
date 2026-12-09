package com.lcs.bff;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.http.MediaType;
import org.springframework.web.util.HtmlUtils;

/**
 * The two pages the BFF itself shows, in the browser's language (Portuguese or English): the account is unavailable,
 * or the sign-in came back failed. Each offers to try again, through the sign-in route.
 */
final class BffPages {

    private BffPages() {}

    static void accountUnavailable(HttpServletRequest request, HttpServletResponse response, String retryUrl)
            throws IOException {
        boolean pt = portuguese(request);
        write(
                response,
                HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                pt ? "Conta indisponível" : "Account unavailable",
                pt
                        ? "Não conseguimos falar com a sua conta agora. Tente de novo em instantes."
                        : "We can't reach your account right now. Please try again in a moment.",
                pt ? "Tentar de novo" : "Try again",
                retryUrl);
    }

    static void signInFailed(HttpServletRequest request, HttpServletResponse response, String retryUrl)
            throws IOException {
        boolean pt = portuguese(request);
        write(
                response,
                HttpServletResponse.SC_UNAUTHORIZED,
                pt ? "Não foi possível entrar" : "Sign-in failed",
                pt ? "Não conseguimos concluir a sua entrada." : "We couldn't finish signing you in.",
                pt ? "Tentar de novo" : "Try again",
                retryUrl);
    }

    private static boolean portuguese(HttpServletRequest request) {
        String language = request.getHeader("Accept-Language");
        return language != null && language.toLowerCase(Locale.ROOT).startsWith("pt");
    }

    private static void write(
            HttpServletResponse response, int status, String title, String message, String action, String retryUrl)
            throws IOException {
        String html = "<!doctype html><html><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>" + HtmlUtils.htmlEscape(title) + "</title>"
                + "<style>body{font-family:system-ui,sans-serif;max-width:28rem;margin:4rem auto;padding:0 1rem}"
                + "a{display:inline-block;margin-top:1rem}</style></head><body>"
                + "<h1>" + HtmlUtils.htmlEscape(title) + "</h1>"
                + "<p>" + HtmlUtils.htmlEscape(message) + "</p>"
                + "<a href=\"" + HtmlUtils.htmlEscape(retryUrl) + "\">" + HtmlUtils.htmlEscape(action) + "</a>"
                + "</body></html>";
        response.setStatus(status);
        response.setHeader("Cache-Control", "no-store");
        response.setContentType(MediaType.TEXT_HTML_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(html);
    }
}
