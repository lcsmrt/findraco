package com.lcs.findraco.transaction.controller;

import com.lcs.findraco.plan.service.PlanContext;
import com.lcs.findraco.shared.web.PageResponse;
import com.lcs.findraco.transaction.request.ChangeImportRowRequest;
import com.lcs.findraco.transaction.request.ImportBatchFilter;
import com.lcs.findraco.transaction.response.ImportBatchResponse;
import com.lcs.findraco.transaction.response.ImportCommitResponse;
import com.lcs.findraco.transaction.response.ImportDraftResponse;
import com.lcs.findraco.transaction.response.ImportDraftRowResponse;
import com.lcs.findraco.transaction.service.ImportCommitService;
import com.lcs.findraco.transaction.service.ImportDraftService;
import com.lcs.findraco.transaction.service.ImportUndoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Imports")
@RestController
@RequestMapping(ImportRoutes.IMPORTS)
public class ImportController {

    private final ImportDraftService draftService;
    private final ImportCommitService commitService;
    private final ImportUndoService undoService;

    public ImportController(
            ImportDraftService draftService, ImportCommitService commitService, ImportUndoService undoService) {
        this.draftService = draftService;
        this.commitService = commitService;
        this.undoService = undoService;
    }

    @Operation(summary = "Reads a bank statement into a draft for review; no transaction is created")
    @PostMapping("/draft")
    public ResponseEntity<ImportDraftResponse> openDraft(@RequestParam("file") MultipartFile file, PlanContext ctx) {
        return ResponseEntity.status(HttpStatus.CREATED).body(draftService.open(file, ctx));
    }

    @Operation(summary = "Lists the plan's past imports the caller may undo, newest first")
    @GetMapping
    public ResponseEntity<PageResponse<ImportBatchResponse>> getImports(
            @ParameterObject @ModelAttribute @Valid ImportBatchFilter filter, PlanContext ctx) {
        return ResponseEntity.ok(PageResponse.from(undoService.list(filter, ctx)));
    }

    @Operation(
            summary =
                    "Undoes an import: the transactions it created go to the trash and the ones it linked give the bank row back")
    @PostMapping("/{batchId}/undo")
    public ResponseEntity<ImportBatchResponse> undo(@PathVariable Long batchId, PlanContext ctx) {
        return ResponseEntity.ok(undoService.undo(batchId, ctx));
    }

    @Operation(summary = "Stores what the caller chose for one row of their draft")
    @PatchMapping("/draft/rows/{rowId}")
    public ResponseEntity<ImportDraftRowResponse> changeRow(
            @PathVariable Long rowId, @RequestBody @Valid ChangeImportRowRequest dto, PlanContext ctx) {
        return ResponseEntity.ok(draftService.changeRow(rowId, dto, ctx));
    }

    @Operation(summary = "Creates the transactions and links the caller's draft asks for, and records the import")
    @PostMapping("/draft/commit")
    public ResponseEntity<ImportCommitResponse> commit(PlanContext ctx) {
        return ResponseEntity.ok(commitService.commit(ctx));
    }

    @Operation(summary = "Discards the caller's draft")
    @DeleteMapping("/draft")
    public ResponseEntity<Void> discardDraft(PlanContext ctx) {
        draftService.discard(ctx);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Fetches the caller's draft with the link candidates of each row")
    @GetMapping("/draft")
    public ResponseEntity<ImportDraftResponse> getDraft(PlanContext ctx) {
        return ResponseEntity.ok(draftService.get(ctx));
    }
}
