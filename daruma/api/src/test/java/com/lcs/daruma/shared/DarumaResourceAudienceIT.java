package com.lcs.daruma.shared;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

/**
 * The web's session and the connector's tokens open only their own side: no bearer token opens the API, and the
 * session does not open the MCP endpoint.
 */
class DarumaResourceAudienceIT extends AbstractDarumaIT {

    private static final String FINDRACO_MCP_AUDIENCE = "http://localhost/mcp";
    private static final String INITIALIZE = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}";

    /** What findraco signed its own web tokens with: a shared secret (HS256), never the account's RSA key. */
    private static String hmacToken() throws JOSEException {
        SignedJWT jwt = new SignedJWT(
                new JWSHeader(JWSAlgorithm.HS256),
                new JWTClaimsSet.Builder().subject("1").build());
        jwt.sign(new MACSigner(new byte[32]));
        return jwt.serialize();
    }

    @Test
    void noBearerTokenOpensTheApi() throws Exception {
        List<String> tokens = List.of(
                hmacToken(),
                token("1", FINDRACO_MCP_AUDIENCE, List.of("findraco.mcp")),
                token("player-x", MCP_AUDIENCE, READ_WRITE));

        for (String bearer : tokens) {
            mockMvc.perform(get(CharacterRoutes.HOME).header(HttpHeaders.AUTHORIZATION, "Bearer " + bearer))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void theWebsSessionDoesNotOpenTheMcpEndpoint() throws Exception {
        mockMvc.perform(post("/daruma/mcp")
                        .with(asPlayer("player-x"))
                        .contentType("application/json")
                        .content(INITIALIZE))
                .andExpect(status().isUnauthorized());
    }
}
