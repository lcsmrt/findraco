-- Import review: an upload no longer writes transactions. It stores a draft (one per member and plan) whose rows carry
-- the proposed action and the member's choices; the commit turns it into transactions and links, records an import
-- batch, and deletes the draft. The batch is what an undo reverts: the transactions it created point at it, and each
-- link keeps the state the linked transaction had before.

CREATE TABLE import_drafts (
    id bigserial NOT NULL,
    plan_id bigint NOT NULL,
    user_id bigint NOT NULL,
    file_name varchar(255) NOT NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    CONSTRAINT pk_import_drafts PRIMARY KEY (id),
    CONSTRAINT fk_import_drafts_plan FOREIGN KEY (plan_id) REFERENCES plans (id) ON DELETE CASCADE,
    CONSTRAINT fk_import_drafts_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uk_import_drafts_plan_user UNIQUE (plan_id, user_id)
);

CREATE INDEX idx_import_drafts_user_id ON import_drafts (user_id);
CREATE INDEX idx_import_drafts_updated_at ON import_drafts (updated_at);

CREATE TABLE import_batches (
    id bigserial NOT NULL,
    plan_id bigint NOT NULL,
    user_id bigint,
    file_name varchar(255) NOT NULL,
    imported_at timestamptz NOT NULL,
    created_count integer NOT NULL,
    linked_count integer NOT NULL,
    ignored_count integer NOT NULL,
    undone_at timestamptz,
    undone_by bigint,
    CONSTRAINT pk_import_batches PRIMARY KEY (id),
    CONSTRAINT fk_import_batches_plan FOREIGN KEY (plan_id) REFERENCES plans (id) ON DELETE CASCADE,
    CONSTRAINT fk_import_batches_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT fk_import_batches_undone_by FOREIGN KEY (undone_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT ck_import_batches_counts CHECK (created_count >= 0 AND linked_count >= 0 AND ignored_count >= 0)
);

CREATE INDEX idx_import_batches_plan_imported_at ON import_batches (plan_id, imported_at DESC);
CREATE INDEX idx_import_batches_user_id ON import_batches (user_id);
CREATE INDEX idx_import_batches_undone_by ON import_batches (undone_by);

CREATE TABLE import_draft_rows (
    id bigserial NOT NULL,
    draft_id bigint NOT NULL,
    position integer NOT NULL,
    date date NOT NULL,
    amount numeric(19, 2) NOT NULL,
    source_text varchar(512) NOT NULL,
    source_ref varchar(255),
    action varchar(16) NOT NULL,
    description varchar(255) NOT NULL,
    category_id bigint,
    kind varchar(32),
    link_transaction_id bigint,
    category_suggested boolean NOT NULL DEFAULT false,
    people_suggested boolean NOT NULL DEFAULT false,
    touched boolean NOT NULL DEFAULT false,
    CONSTRAINT pk_import_draft_rows PRIMARY KEY (id),
    CONSTRAINT fk_import_draft_rows_draft FOREIGN KEY (draft_id) REFERENCES import_drafts (id) ON DELETE CASCADE,
    CONSTRAINT fk_import_draft_rows_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE SET NULL,
    CONSTRAINT fk_import_draft_rows_link_transaction FOREIGN KEY (link_transaction_id) REFERENCES transactions (id)
        ON DELETE SET NULL,
    CONSTRAINT uk_import_draft_rows_draft_position UNIQUE (draft_id, position),
    CONSTRAINT ck_import_draft_rows_action CHECK (action IN ('IMPORT', 'LINK', 'IGNORE', 'ALREADY_IMPORTED')),
    CONSTRAINT ck_import_draft_rows_kind CHECK (kind IN ('TRANSFER', 'CARD_BILL_PAYMENT', 'SAVINGS', 'REFUND'))
);

CREATE INDEX idx_import_draft_rows_category_id ON import_draft_rows (category_id);
CREATE INDEX idx_import_draft_rows_link_transaction_id ON import_draft_rows (link_transaction_id);

CREATE TABLE import_draft_row_people (
    id bigserial NOT NULL,
    row_id bigint NOT NULL,
    member_user_id bigint,
    contact_id bigint,
    CONSTRAINT pk_import_draft_row_people PRIMARY KEY (id),
    CONSTRAINT fk_import_draft_row_people_row FOREIGN KEY (row_id) REFERENCES import_draft_rows (id) ON DELETE CASCADE,
    CONSTRAINT fk_import_draft_row_people_member FOREIGN KEY (member_user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_import_draft_row_people_contact FOREIGN KEY (contact_id) REFERENCES contacts (id) ON DELETE CASCADE,
    CONSTRAINT ck_import_draft_row_people_member_or_contact CHECK ((member_user_id IS NULL) <> (contact_id IS NULL))
);

CREATE INDEX idx_import_draft_row_people_row_id ON import_draft_row_people (row_id);
CREATE INDEX idx_import_draft_row_people_member_user_id ON import_draft_row_people (member_user_id);
CREATE INDEX idx_import_draft_row_people_contact_id ON import_draft_row_people (contact_id);

CREATE TABLE import_batch_links (
    id bigserial NOT NULL,
    batch_id bigint NOT NULL,
    transaction_id bigint NOT NULL,
    previous_confirmation varchar(16) NOT NULL,
    previous_start_date date NOT NULL,
    CONSTRAINT pk_import_batch_links PRIMARY KEY (id),
    CONSTRAINT fk_import_batch_links_batch FOREIGN KEY (batch_id) REFERENCES import_batches (id) ON DELETE CASCADE,
    CONSTRAINT fk_import_batch_links_transaction FOREIGN KEY (transaction_id) REFERENCES transactions (id)
        ON DELETE CASCADE,
    CONSTRAINT ck_import_batch_links_confirmation CHECK (previous_confirmation IN ('BY_DATE', 'REQUIRED', 'CONFIRMED'))
);

CREATE INDEX idx_import_batch_links_batch_id ON import_batch_links (batch_id);
CREATE INDEX idx_import_batch_links_transaction_id ON import_batch_links (transaction_id);

ALTER TABLE transactions ADD COLUMN import_batch_id bigint;
ALTER TABLE transactions
    ADD CONSTRAINT fk_transactions_import_batch FOREIGN KEY (import_batch_id) REFERENCES import_batches (id)
        ON DELETE SET NULL;
CREATE INDEX idx_transactions_import_batch_id ON transactions (import_batch_id);

-- The import's memory reads the plan's transactions by their normalised bank text: lower case, runs of spaces
-- collapsed, ends trimmed (the same expression as ImportMemory).
CREATE INDEX idx_transactions_plan_normalised_source_text
    ON transactions (plan_id, lower(regexp_replace(btrim(source_text), '\s+', ' ', 'g')))
    WHERE source_text IS NOT NULL;

ALTER TABLE transaction_deletions DROP CONSTRAINT ck_transaction_deletions_kind;
ALTER TABLE transaction_deletions
    ADD CONSTRAINT ck_transaction_deletions_kind CHECK (kind IN ('TRANSACTION', 'SERIES', 'IMPORT'));
