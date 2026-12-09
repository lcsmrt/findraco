package com.lcs.findraco.transaction.model;

import com.lcs.findraco.plan.model.Contact;
import com.lcs.findraco.user.model.User;
import jakarta.persistence.*;
import org.jspecify.annotations.Nullable;

/** One person a draft row is attributed to: a member or a contact. A part of its row, changed only through it. */
@Entity
@Table(name = "import_draft_row_people")
public class ImportDraftRowPerson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "row_id")
    private ImportDraftRow row;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_user_id")
    private User member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_id")
    private Contact contact;

    protected ImportDraftRowPerson() {}

    ImportDraftRowPerson(ImportDraftRow row, Share share) {
        this.row = row;
        this.member = share.member();
        this.contact = share.contact();
    }

    public ImportDraftRow getRow() {
        return row;
    }

    public @Nullable User getMember() {
        return member;
    }

    public @Nullable Contact getContact() {
        return contact;
    }

    /** The party as a share with no amount: the split of the created transaction is always equal. */
    public Share toShare() {
        return new Share(member, contact, null);
    }
}
