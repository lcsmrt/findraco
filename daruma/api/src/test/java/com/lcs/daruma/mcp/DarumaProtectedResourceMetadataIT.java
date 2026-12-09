package com.lcs.daruma.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.support.AbstractDarumaIT;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

/** A call to Daruma's MCP endpoint without a token learns where its metadata is (RFC 9728) and which scopes to ask. */
class DarumaProtectedResourceMetadataIT extends AbstractDarumaIT {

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
