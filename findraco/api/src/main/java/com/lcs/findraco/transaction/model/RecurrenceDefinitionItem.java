package com.lcs.findraco.transaction.model;

import com.lcs.findraco.category.model.Category;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

/** One line of a series' breakdown; every occurrence of the series carries a copy of it. */
@Entity
@Table(name = "recurrence_definition_items")
public class RecurrenceDefinitionItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "definition_id")
    private RecurrenceDefinition definition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    private String description;

    private BigDecimal amount;

    private Integer quantity = 1;

    protected RecurrenceDefinitionItem() {}

    RecurrenceDefinitionItem(RecurrenceDefinition definition, ItemDraft draft) {
        this.definition = definition;
        this.category = draft.category();
        this.description = draft.description();
        this.amount = draft.amount();
        this.quantity = draft.quantity() != null ? draft.quantity() : 1;
    }

    public ItemDraft toDraft() {
        return new ItemDraft(description, amount, quantity, category);
    }

    public Long getId() {
        return id;
    }

    public RecurrenceDefinition getDefinition() {
        return definition;
    }

    public @Nullable Category getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Integer getQuantity() {
        return quantity;
    }
}
