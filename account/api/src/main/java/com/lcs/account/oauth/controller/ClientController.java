package com.lcs.account.oauth.controller;

import com.lcs.account.oauth.response.ClientResponse;
import com.lcs.account.oauth.service.OAuthClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Clients")
@RestController
@Validated
public class ClientController {

    private final OAuthClientService clientService;

    public ClientController(OAuthClientService clientService) {
        this.clientService = clientService;
    }

    @Operation(
            summary =
                    "Names a client for the sign-in and consent pages: its name, the host of the redirect its pending request asked for, and the app's home for first-party apps; 404 for an unknown client")
    @SecurityRequirements
    @GetMapping(ClientRoutes.CLIENT)
    public ResponseEntity<ClientResponse> client(
            @RequestParam("client_id") @Size(max = 500) String clientId,
            @RequestParam(value = "state", required = false) @Size(max = 500) String state) {
        return ResponseEntity.ok(clientService.client(clientId, state));
    }
}
