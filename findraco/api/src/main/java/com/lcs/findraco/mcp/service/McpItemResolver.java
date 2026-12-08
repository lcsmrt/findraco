package com.lcs.findraco.mcp.service;

import com.lcs.findraco.mcp.request.McpItemRequest;
import com.lcs.findraco.plan.service.PlanContext;
import com.lcs.findraco.transaction.request.TransactionItemRequest;
import java.util.List;
import org.springframework.stereotype.Service;

/** Turns the items Claude passes, with their category names, into the items the API takes. */
@Service
public class McpItemResolver {

    private final McpCategoryResolver categories;

    public McpItemResolver(McpCategoryResolver categories) {
        this.categories = categories;
    }

    /** The items in the order given; an unknown or ambiguous category name is refused like any other name. */
    public List<TransactionItemRequest> resolve(List<McpItemRequest> items, String planName, PlanContext ctx) {
        return items.stream()
                .map(item -> new TransactionItemRequest(
                        item.description(),
                        item.amount(),
                        item.category() == null || item.category().isBlank()
                                ? null
                                : categories.resolve(item.category(), planName, ctx),
                        item.quantity()))
                .toList();
    }
}
