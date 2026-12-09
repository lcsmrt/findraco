-- A trashed transaction no longer holds its bank reference: the same bank row can be imported again after an
-- undo (IMPR-37). Restoring one whose reference is live again is refused by the service before it reaches this key.
DROP INDEX uk_transactions_plan_source_ref;
CREATE UNIQUE INDEX uk_transactions_plan_source_ref
    ON public.transactions (plan_id, source_ref) WHERE source_ref IS NOT NULL AND deletion_id IS NULL;
