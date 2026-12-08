package com.lcs.daruma.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.support.AbstractDarumaIT;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

/** Daruma's MCP endpoint says who it is and where to sign in (RFC 9728), on its own path, to anyone. */
class DarumaProtectedResourceMetadataIT extends AbstractDarumaIT {

    @Test
    void metadataNamesDarumaResourceAndIssuer() throws Exception {
        mockMvc.perform(get("/daruma/.well-known/oauth-protected-resource"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.resource").value(MCP_AUDIENCE))
                .andExpect(jsonPath("$.authorization_servers[0]").value(ISSUER))
                .andExpect(jsonPath("$.authorization_servers.length()").value(1))
                .andExpect(jsonPath("$.scopes_supported.length()").value(2))
                .andExpect(jsonPath("$.scopes_supported[0]").value("daruma.read"))
                .andExpect(jsonPath("$.scopes_supported[1]").value("daruma.write"))
                .andExpect(jsonPath("$.bearer_methods_supported[0]").value("header"));
    }

    @Test
    void aCallWithoutATokenGetsTheChallengeThatPointsToTheMetadata() throws Exception {
        String challenge = mockMvc.perform(post("/daruma/mcp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}"))
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse()
                .getHeader(HttpHeaders.WWW_AUTHENTICATE);

        assertThat(challenge)
                .isEqualTo(
                        "Bearer resource_metadata=\"http://daruma.localhost/.well-known/oauth-protected-resource/mcp\", "
                                + "scope=\"daruma.read daruma.write\"");
    }
}
