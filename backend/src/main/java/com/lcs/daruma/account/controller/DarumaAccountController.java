package com.lcs.daruma.account.controller;

import com.lcs.daruma.account.request.DeleteDataRequest;
import com.lcs.daruma.account.response.ExportResponse;
import com.lcs.daruma.account.service.DarumaAccountService;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Account")
public class DarumaAccountController {

    private final DarumaAccountService accountService;

    public DarumaAccountController(DarumaAccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(summary = "Exports every fact and pause of the player")
    @GetMapping(DarumaAccountRoutes.EXPORT)
    public ResponseEntity<ExportResponse> exportData(@CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(accountService.export(player));
    }

    @Operation(summary = "Deletes every Daruma record of the player, once confirmed by typing APAGAR")
    @DeleteMapping(DarumaAccountRoutes.DATA)
    public ResponseEntity<Void> deleteData(
            @RequestBody @Valid DeleteDataRequest request, @CurrentPlayer PlayerRef player) {
        accountService.deleteAll(player, request);
        return ResponseEntity.noContent().build();
    }
}
