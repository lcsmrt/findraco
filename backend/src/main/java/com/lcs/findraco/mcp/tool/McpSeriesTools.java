package com.lcs.findraco.mcp.tool;

import com.lcs.findraco.mcp.exception.McpToolException;
import com.lcs.findraco.mcp.request.McpItemRequest;
import com.lcs.findraco.mcp.response.McpItemResponse;
import com.lcs.findraco.mcp.response.McpSeriesResponse;
import com.lcs.findraco.mcp.service.McpCategoryResolver;
import com.lcs.findraco.mcp.service.McpItemResolver;
import com.lcs.findraco.mcp.service.McpMemberResolver;
import com.lcs.findraco.mcp.service.McpToolRunner;
import com.lcs.findraco.mcp.service.McpValidation;
import com.lcs.findraco.transaction.model.RecurrenceInterval;
import com.lcs.findraco.transaction.model.RecurrenceMode;
import com.lcs.findraco.transaction.model.SplitMode;
import com.lcs.findraco.transaction.model.TransactionType;
import com.lcs.findraco.transaction.request.CreateSeriesRequest;
import com.lcs.findraco.transaction.request.TransactionParticipantRequest;
import com.lcs.findraco.transaction.response.TransactionResponse;
import com.lcs.findraco.transaction.response.TransactionSeriesResponse;
import com.lcs.findraco.transaction.service.TransactionService;
import com.lcs.findraco.user.service.UserService;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class McpSeriesTools {

    private final McpToolRunner runner;
    private final McpCategoryResolver categories;
    private final McpMemberResolver members;
    private final McpItemResolver itemResolver;
    private final McpValidation validation;
    private final TransactionService transactionService;
    private final UserService userService;

    public McpSeriesTools(
            McpToolRunner runner,
            McpCategoryResolver categories,
            McpMemberResolver members,
            McpItemResolver itemResolver,
            McpValidation validation,
            TransactionService transactionService,
            UserService userService) {
        this.runner = runner;
        this.categories = categories;
        this.members = members;
        this.itemResolver = itemResolver;
        this.validation = validation;
        this.transactionService = transactionService;
        this.userService = userService;
    }

    @McpTool(
            name = "create_series",
            title = "Create series",
            description = "Records an installment purchase or a monthly recurring bill or income in a plan. Mode "
                    + "INSTALLMENT takes parcels (2 to 120) and creates one transaction per parcel, \"description "
                    + "(k/N)\", one a month; currentParcel (default 1) is the parcel that falls on startDate, so "
                    + "\"10x, already paid 3\" is parcels 10 and currentParcel 4, and parcels before it are not "
                    + "created. The amount is per parcel. Mode RECURRING repeats every month from startDate until "
                    + "endDate, or without an end when endDate is omitted (the app keeps generating the coming "
                    + "months). startDate is today unless given. Category, attributedTo and items work as in "
                    + "create_transaction (items are copied onto every occurrence, per parcel for installments; "
                    + "their sum at most the amount). Occurrences wait for their confirmation unless "
                    + "requiresConfirmation is false. Returns the series' description, amount, mode, first and last "
                    + "dates (no last date when open-ended), how many occurrences were created and the items.",
            annotations = @McpTool.McpAnnotations(destructiveHint = false, openWorldHint = false))
    public CallToolResult createSeries(
            @McpToolParam(description = "DEBIT for an expense, CREDIT for income") TransactionType type,
            @McpToolParam(description = "Amount of each occurrence, positive with at most 2 decimal places")
                    BigDecimal amount,
            @McpToolParam(description = "What it is, up to 245 characters; installments add \"(k/N)\"")
                    String description,
            @McpToolParam(description = "INSTALLMENT for N parcels, RECURRING for a monthly repetition")
                    RecurrenceMode mode,
            @McpToolParam(required = false, description = "INSTALLMENT only: the number of parcels, 2 to 120")
                    Integer parcels,
            @McpToolParam(
                            required = false,
                            description = "INSTALLMENT only: the parcel that falls on startDate, 1 when omitted")
                    Integer currentParcel,
            @McpToolParam(
                            required = false,
                            description = "Date of the first occurrence (YYYY-MM-DD); today when omitted")
                    LocalDate startDate,
            @McpToolParam(required = false, description = "RECURRING only: last date (YYYY-MM-DD); none when omitted")
                    LocalDate endDate,
            @McpToolParam(required = false, description = "Category name; uncategorized when omitted") String category,
            @McpToolParam(
                            required = false,
                            description = "Names of the plan members or contacts it is for (first or full name), "
                                    + "at most 20; the amount is split equally between them. The user when omitted")
                    List<String> attributedTo,
            @McpToolParam(
                            required = false,
                            description = "The lines every occurrence is made of, at most 100; their sum at most the "
                                    + "amount")
                    List<McpItemRequest> items,
            @McpToolParam(
                            required = false,
                            description = "false when each occurrence counts at once without a confirmation; true "
                                    + "when omitted")
                    Boolean requiresConfirmation,
            @McpToolParam(required = false, description = "Plan name or id; the default plan when omitted")
                    String plan) {
        return runner.inPlan("create_series", plan, resolved -> {
            if (mode != RecurrenceMode.INSTALLMENT && (parcels != null || currentParcel != null)) {
                throw new McpToolException("parcels and currentParcel are for mode INSTALLMENT only.");
            }
            if (mode == RecurrenceMode.INSTALLMENT && endDate != null) {
                throw new McpToolException(
                        "endDate is for mode RECURRING only; an installment ends at its last parcel.");
            }
            List<TransactionParticipantRequest> participants = attributedTo == null || attributedTo.isEmpty()
                    ? null
                    : members.resolve(attributedTo, resolved.name(), resolved.ctx());
            Long categoryId = category == null || category.isBlank()
                    ? null
                    : categories.resolve(category, resolved.name(), resolved.ctx());
            LocalDate start = startDate != null
                    ? startDate
                    : userService.today(resolved.ctx().userId());
            CreateSeriesRequest request = validation.valid(new CreateSeriesRequest(
                    type,
                    amount,
                    description,
                    categoryId,
                    mode,
                    start,
                    parcels,
                    currentParcel,
                    RecurrenceInterval.MONTHLY,
                    endDate,
                    SplitMode.EQUAL,
                    participants,
                    items == null || items.isEmpty()
                            ? null
                            : itemResolver.resolve(items, resolved.name(), resolved.ctx()),
                    requiresConfirmation));
            TransactionSeriesResponse created = transactionService.createSeries(request, resolved.ctx());
            List<TransactionResponse> occurrences = created.occurrences().stream()
                    .sorted(Comparator.comparing(TransactionResponse::startDate))
                    .toList();
            TransactionResponse first = occurrences.getFirst();
            boolean openEnded = mode == RecurrenceMode.RECURRING && endDate == null;
            return new McpSeriesResponse(
                    resolved.name(),
                    description,
                    amount,
                    mode,
                    first.startDate(),
                    openEnded ? null : occurrences.getLast().startDate(),
                    created.count(),
                    first.items().stream().map(McpItemResponse::from).toList());
        });
    }
}
