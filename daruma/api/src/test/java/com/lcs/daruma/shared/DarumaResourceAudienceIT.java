package com.lcs.daruma.shared;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.support.AbstractIntegrationTest;
import com.lcs.daruma.support.DarumaTokens;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

/** Daruma accepts only the tokens issued for it: another audience, another signature or the other resource is a 401. */
class DarumaResourceAudienceIT extends AbstractIntegrationTest {

    private static final String FINDRACO_MCP_AUDIENCE = "http://localhost/mcp";

    @Autowired
    private JWKSource<SecurityContext> jwkSource;

    /** What findraco signs its own session tokens with: a shared secret (HS256), never the issuer's RSA key. */
    private static String sessionToken() throws JOSEException {
        SignedJWT jwt = new SignedJWT(
                new JWSHeader(JWSAlgorithm.HS256),
                new JWTClaimsSet.Builder().subject("1").build());
        jwt.sign(new MACSigner(new byte[32]));
        return jwt.serialize();
    }

    @Test
    void findracoTokensAreRefusedByDaruma() throws Exception {
        String sessionToken = "Bearer " + sessionToken();
        String mcpToken =
                "Bearer " + DarumaTokens.token(jwkSource, "1", FINDRACO_MCP_AUDIENCE, List.of("findraco.mcp"));

        for (String bearer : List.of(sessionToken, mcpToken)) {
            mockMvc.perform(get(CharacterRoutes.HOME).header(HttpHeaders.AUTHORIZATION, bearer))
                    .andExpect(status().isUnauthorized());
            mockMvc.perform(post("/daruma/mcp")
                            .header(HttpHeaders.AUTHORIZATION, bearer)
                            .contentType("application/json")
                            .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void darumaMcpAndApiTokensAreNotInterchangeable() throws Exception {
        String apiToken = DarumaTokens.token(jwkSource, "player-x", DarumaTokens.API_AUDIENCE, DarumaTokens.READ_WRITE);
        String mcpToken = DarumaTokens.token(jwkSource, "player-x", DarumaTokens.MCP_AUDIENCE, DarumaTokens.READ_WRITE);

        mockMvc.perform(post("/daruma/mcp")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken)
                        .contentType("application/json")
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get(CharacterRoutes.HOME).header(HttpHeaders.AUTHORIZATION, "Bearer " + mcpToken))
                .andExpect(status().isUnauthorized());
    }
}
