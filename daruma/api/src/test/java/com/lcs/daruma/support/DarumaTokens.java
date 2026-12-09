package com.lcs.daruma.support;

import com.lcs.bff.fake.FakeAccount;
import java.util.List;

/**
 * The account, faked at its HTTP boundary, as the Daruma ITs see it: one for the JVM (every IT shares one application
 * context), the issuer of every player's rows and of the connector's access tokens. A player is only an issuer and a
 * subject.
 */
public final class DarumaTokens {

    public static final FakeAccount ACCOUNT = new FakeAccount("daruma", "daruma-test-secret");
    public static final String ISSUER = ACCOUNT.issuer();
    public static final String MCP_AUDIENCE = "http://daruma.localhost/mcp";
    public static final List<String> READ_WRITE = List.of("daruma.read", "daruma.write");

    private DarumaTokens() {}

    /** An access token as the account signs it for the connector, with the given audience and scopes. */
    public static String token(String subject, String audience, List<String> scopes) {
        return ACCOUNT.accessToken(subject, audience, scopes);
    }

    /** A connector token for Daruma's MCP endpoint with read and write scope. */
    public static String mcp(String subject) {
        return token(subject, MCP_AUDIENCE, READ_WRITE);
    }
}
