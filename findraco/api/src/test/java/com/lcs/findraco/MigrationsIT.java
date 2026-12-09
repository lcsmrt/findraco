package com.lcs.findraco;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.user.model.User;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Proves the FULL Flyway chain (V1..latest) is applied on the test database and that
 * no drift exists between the Flyway-built schema and the JPA entity model under
 * {@code ddl-auto=validate}.
 *
 * <p>The container is one per JVM, so Flyway runs the chain once, against a genuinely
 * empty database, the first time any {@code *IT} boots a context. This test does not
 * depend on which class that was: it inspects {@link Flyway#info()} and asserts that the
 * *exact* set of applied versions matches the *exact* set of {@code V*.sql} files on disk,
 * one-to-one, all in {@link MigrationState#SUCCESS}. That catches a missing, skipped, or
 * silently renamed migration file, which {@code HarnessSmokeIT}'s "at least one success"
 * check would not.
 */
class MigrationsIT extends AbstractIntegrationTest {

    private static final String SCRATCH_DATABASE = "findraco_test_v13_scratch";

    private static final Pattern MIGRATION_FILE_PATTERN = Pattern.compile("V(\\d+(?:_\\d+)*)__.*\\.sql");

    @Autowired
    private Flyway flyway;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private PostgreSQLContainer postgres;

    @Test
    void contextLoadsUnderDdlAutoValidateWithNoEntitySchemaDrift() {
        // application-test.properties pins spring.jpa.hibernate.ddl-auto=validate.
        // If the Flyway-built schema had drifted from the JPA entity mappings
        // (missing column, wrong type, renamed table, ...), Hibernate would throw
        // a SchemaManagementException during context refresh and this whole class
        // would never reach a @Test method. Asserting on the context here makes
        // that guarantee explicit and first-class rather than an implicit side
        // effect of every other *IT extending AbstractIntegrationTest.
        assertThat(applicationContext).isNotNull();
        assertThat(dataSource).isNotNull();
    }

    @Test
    void everyMigrationOnDiskIsAppliedAndSuccessful() throws IOException {
        List<String> versionsOnDisk = migrationVersionsOnDisk();
        assertThat(versionsOnDisk)
                .as("sanity check: migration files must be discoverable on the classpath")
                .isNotEmpty();

        MigrationInfo[] applied = flyway.info().applied();
        List<String> appliedVersions = Arrays.stream(applied)
                .map(MigrationInfo::getVersion)
                .filter(v -> v != null)
                .map(v -> v.getVersion())
                .collect(Collectors.toList());

        assertThat(appliedVersions)
                .as("every V*.sql file on disk must be applied, in order, with none missing/renamed/extra")
                .containsExactlyElementsOf(versionsOnDisk);

        // A database adopted via baseline-on-migrate reports its baseline row as BASELINE.
        assertThat(applied)
                .as("every applied migration must report state SUCCESS (or BASELINE for the baseline row)")
                .filteredOn(info -> info.getState() != MigrationState.BASELINE
                        || !info.getVersion().equals(flyway.getConfiguration().getBaselineVersion()))
                .extracting(MigrationInfo::getState)
                .containsOnly(MigrationState.SUCCESS);
    }

    /**
     * V11 (categories revamp): a category row written with only the pre-V11 columns, i.e. what
     * every existing category looks like after the migration, is a root with no owner and no
     * per-member limits.
     */
    @Test
    void existingCategoriesBecomeRootsWithNoOwnerAndNoMemberLimits() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        Plan plan = fixtures.aPlan(fixtures.aUser());
        Long categoryId = insertLegacyCategory(jdbc, plan, "Groceries");

        Map<String, Object> row =
                jdbc.queryForMap("SELECT parent_id, owner_user_id FROM categories WHERE id = ?", categoryId);
        assertThat(row.get("parent_id")).isNull();
        assertThat(row.get("owner_user_id")).isNull();

        Integer memberLimits = jdbc.queryForObject(
                "SELECT COUNT(*) FROM category_member_limits WHERE category_id = ?", Integer.class, categoryId);
        assertThat(memberLimits).isZero();
    }

    @Test
    void memberLimitForTheSameCategoryAndMemberTwiceIsRejectedByTheDatabase() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        User member = fixtures.aUser();
        Plan plan = fixtures.aPlan(member);
        Long categoryId = insertLegacyCategory(jdbc, plan, "Groceries");

        insertMemberLimit(jdbc, categoryId, member.getId(), "260.00");

        assertThatThrownBy(() -> insertMemberLimit(jdbc, categoryId, member.getId(), "140.00"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_cml_category_member");
    }

    @Test
    void negativeMemberLimitAmountIsRejectedByTheDatabase() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        User member = fixtures.aUser();
        Plan plan = fixtures.aPlan(member);
        Long categoryId = insertLegacyCategory(jdbc, plan, "Groceries");

        assertThatThrownBy(() -> insertMemberLimit(jdbc, categoryId, member.getId(), "-0.01"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_cml_amount_non_negative");

        insertMemberLimit(jdbc, categoryId, member.getId(), "0.00");
        Integer stored = jdbc.queryForObject(
                "SELECT COUNT(*) FROM category_member_limits WHERE category_id = ?", Integer.class, categoryId);
        assertThat(stored).isEqualTo(1);
    }

    /** V13: both renamed tables carry only names under the pk_/uk_/fk_/idx_/ck_ convention. */
    @Test
    void transactionsAndCategoriesCarryTheConventionalConstraintAndIndexNames() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);

        assertThat(namesOf(jdbc, "SELECT conname FROM pg_constraint WHERE conrelid = 'public.transactions'::regclass"))
                .containsExactlyInAnyOrder(
                        "pk_transactions",
                        "ck_transactions_type",
                        "ck_transactions_amount_positive",
                        "ck_transactions_parcels_number",
                        "ck_transactions_split_mode",
                        "ck_transactions_confirmation",
                        "fk_transactions_plans",
                        "fk_transactions_created_by",
                        "fk_transactions_categories",
                        "fk_transactions_recurrence_definitions",
                        "fk_transactions_deletion",
                        "ck_transactions_kind",
                        "fk_transactions_repayment_contact",
                        "ck_transactions_repayment_contact",
                        "fk_transactions_import_batch");
        assertThat(namesOf(jdbc, "SELECT conname FROM pg_constraint WHERE conrelid = 'public.categories'::regclass"))
                .containsExactlyInAnyOrder(
                        "pk_categories",
                        "ck_categories_type",
                        "ck_categories_spending_limit_non_negative",
                        "fk_categories_plans",
                        "fk_categories_parent",
                        "fk_categories_owner_user");
        assertThat(namesOf(jdbc, "SELECT indexname FROM pg_indexes WHERE tablename = 'transactions'"))
                .containsExactlyInAnyOrder(
                        "pk_transactions",
                        "idx_transactions_start_date",
                        "idx_transactions_plan_id",
                        "idx_transactions_plan_id_start_date",
                        "idx_transactions_plan_id_series_id",
                        "idx_transactions_recurrence_definition_id",
                        "idx_transactions_created_by",
                        "idx_transactions_category_id",
                        "idx_transactions_deletion_id",
                        "idx_transactions_repayment_contact_id",
                        "idx_transactions_import_batch_id",
                        "idx_transactions_plan_normalised_source_text",
                        "uk_transactions_plan_source_ref");
        assertThat(namesOf(jdbc, "SELECT indexname FROM pg_indexes WHERE tablename = 'categories'"))
                .containsExactlyInAnyOrder(
                        "pk_categories",
                        "idx_categories_parent_id",
                        "idx_categories_plan_id",
                        "idx_categories_owner_user_id");
        assertThat(namesOf(
                        jdbc,
                        "SELECT sequencename FROM pg_sequences WHERE sequencename IN "
                                + "('transactions_id_seq', 'categories_id_seq')"))
                .containsExactlyInAnyOrder("transactions_id_seq", "categories_id_seq");
    }

    /** V14: every instant column is timestamptz, and the old UTC wall-clock values keep their instant. */
    @Test
    void instantColumnsAreTimestamptz() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);

        assertThat(namesOf(
                        jdbc,
                        "SELECT table_name || '.' || column_name FROM information_schema.columns "
                                + "WHERE table_schema = 'public' AND table_name <> 'flyway_schema_history' "
                                + "AND data_type = 'timestamp without time zone'"))
                .isEmpty();
        assertThat(namesOf(
                        jdbc,
                        "SELECT table_name || '.' || column_name FROM information_schema.columns "
                                + "WHERE table_schema = 'public' AND data_type = 'timestamp with time zone'"))
                .containsExactlyInAnyOrder(
                        "password_reset_tokens.expires_at",
                        "user_sessions.expires_at",
                        "user_sessions.replaced_at",
                        "user_sessions.created_at",
                        "plans.deleted_at",
                        "transaction_deletions.deleted_at",
                        "contacts.archived_at",
                        "contacts.created_at",
                        "import_drafts.created_at",
                        "import_drafts.updated_at",
                        "import_batches.imported_at",
                        "import_batches.undone_at",
                        "plan_invitations.expires_at",
                        "oauth2_authorization.authorization_code_issued_at",
                        "oauth2_authorization.authorization_code_expires_at",
                        "oauth2_authorization.access_token_issued_at",
                        "oauth2_authorization.access_token_expires_at",
                        "oauth2_authorization.oidc_id_token_issued_at",
                        "oauth2_authorization.oidc_id_token_expires_at",
                        "oauth2_authorization.refresh_token_issued_at",
                        "oauth2_authorization.refresh_token_expires_at",
                        "oauth2_authorization.user_code_issued_at",
                        "oauth2_authorization.user_code_expires_at",
                        "oauth2_authorization.device_code_issued_at",
                        "oauth2_authorization.device_code_expires_at");
    }

    /** V25: Spring Authorization Server's grant and consent tables, with grants indexed by their user. */
    @Test
    void oauthTablesExist() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);

        assertThat(namesOf(
                        jdbc,
                        "SELECT conname FROM pg_constraint WHERE conrelid IN "
                                + "('public.oauth2_authorization'::regclass, "
                                + "'public.oauth2_authorization_consent'::regclass)"))
                .containsExactlyInAnyOrder("pk_oauth2_authorization", "pk_oauth2_authorization_consent");
        assertThat(namesOf(
                        jdbc,
                        "SELECT indexdef FROM pg_indexes WHERE tablename = 'oauth2_authorization' "
                                + "AND indexname = 'idx_oauth2_authorization_principal_name'"))
                .singleElement()
                .asString()
                .contains("(principal_name)");
    }

    @Test
    void timestampsAreReadAsUtcAndExistingUsersGetTheDefaultZone() {
        migrateScratchDatabase(
                "13",
                "INSERT INTO users (id, email, name, password) VALUES (1, 'a@b.c', 'A', 'x');"
                        + "INSERT INTO password_reset_tokens (user_id, token_hash, expires_at) "
                        + "VALUES (1, 'h', '2026-01-01 12:00:00')",
                scratch -> {
                    OffsetDateTime expiresAt = scratch.queryForObject(
                            "SELECT expires_at FROM password_reset_tokens", OffsetDateTime.class);
                    assertThat(expiresAt).isNotNull();
                    assertThat(expiresAt.toInstant()).isEqualTo(Instant.parse("2026-01-01T12:00:00Z"));
                    Map<String, Object> user = scratch.queryForMap("SELECT time_zone, time_zone_mode FROM users");
                    assertThat(user)
                            .containsEntry("time_zone", "America/Sao_Paulo")
                            .containsEntry("time_zone_mode", "AUTOMATIC");
                });
    }

    @Test
    void timeZoneModeOutsideTheEnumIsRejectedByTheDatabase() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        User user = fixtures.aUser();

        assertThatThrownBy(
                        () -> jdbc.update("UPDATE users SET time_zone_mode = 'SOMETIMES' WHERE id = ?", user.getId()))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_users_time_zone_mode");
    }

    /** V16 (BST-12 AC 3): every foreign key is the first column of some index. */
    @Test
    void everyForeignKeyIsIndexed() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);

        assertThat(namesOf(
                        jdbc,
                        "SELECT c.conrelid::regclass::text || ' ' || c.conname FROM pg_constraint c "
                                + "WHERE c.contype = 'f' AND c.connamespace = 'public'::regnamespace "
                                + "AND NOT EXISTS (SELECT 1 FROM pg_index i WHERE i.indrelid = c.conrelid "
                                + "AND i.indkey[0] = c.conkey[1])"))
                .isEmpty();
    }

    /** V16 (BST-12 AC 1, 2): every constraint follows the pk_/uk_/fk_/ck_ convention. */
    @Test
    void everyConstraintCarriesAConventionalName() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);

        assertThat(namesOf(
                        jdbc,
                        "SELECT conname FROM pg_constraint WHERE connamespace = 'public'::regnamespace "
                                + "AND conrelid <> 'public.flyway_schema_history'::regclass "
                                + "AND conname !~ '^(pk|uk|fk|ck)_'"))
                .isEmpty();
    }

    @Test
    void importedReferencesAreUniquePerPlanButOptional() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Plan other = fixtures.aPlan(owner);

        insertTransaction(jdbc, plan, owner, "10.00", null);
        insertTransaction(jdbc, plan, owner, "10.00", null);
        insertTransaction(jdbc, plan, owner, "10.00", "ref-1");
        insertTransaction(jdbc, other, owner, "10.00", "ref-1");

        assertThatThrownBy(() -> insertTransaction(jdbc, plan, owner, "10.00", "ref-1"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_transactions_plan_source_ref");
    }

    @Test
    void aTransactionAmountThatIsNotPositiveIsRejectedByTheDatabase() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);

        assertThatThrownBy(() -> insertTransaction(jdbc, plan, owner, "0.00", null))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_transactions_amount_positive");
    }

    @Test
    void transactionKindIsAClosedNullableSet() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);

        insertTransaction(jdbc, plan, owner, "10.00", null);
        for (String kind : List.of("TRANSFER", "CARD_BILL_PAYMENT", "SAVINGS", "REFUND")) {
            jdbc.update("UPDATE transactions SET kind = ? WHERE plan_id = ?", kind, plan.getId());
        }

        assertThat(jdbc.queryForObject(
                        "SELECT is_nullable FROM information_schema.columns "
                                + "WHERE table_name = 'transactions' AND column_name = 'kind'",
                        String.class))
                .isEqualTo("YES");
        insertTransaction(jdbc, plan, owner, "20.00", null);
        assertThat(jdbc.queryForList(
                        "SELECT kind FROM transactions WHERE plan_id = ? AND amount = 20.00",
                        String.class,
                        plan.getId()))
                .singleElement()
                .isNull();
        assertThatThrownBy(() -> jdbc.update("UPDATE transactions SET kind = 'OTHER' WHERE plan_id = ?", plan.getId()))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_transactions_kind");
    }

    @Test
    void aNegativeSpendingLimitIsRejectedByTheDatabase() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        Plan plan = fixtures.aPlan(fixtures.aUser());

        assertThatThrownBy(() -> jdbc.update(
                        "INSERT INTO categories (plan_id, type, description, spending_limit) "
                                + "VALUES (?, 'DEBIT', 'Rent', -1.00)",
                        plan.getId()))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_categories_spending_limit_non_negative");
    }

    @Test
    void aUserWithoutANameOrWithARepeatedEmailIsRejectedByTheDatabase() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        User user = fixtures.aUser();

        assertThatThrownBy(() -> jdbc.update("INSERT INTO users (email, name, password) VALUES ('x@y.z', NULL, 'p')"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("name");
        assertThatThrownBy(() -> jdbc.update(
                        "INSERT INTO users (email, name, password) VALUES (?, 'Other', 'p')", user.getEmail()))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_users_email");
    }

    /** Each case seeds one violation before V16 and expects the migration to abort naming it. */
    @Test
    void hardeningMigrationAbortsNamingEachViolation() {
        String user = "INSERT INTO users (id, email, name, password) VALUES (1, 'a@b.c', 'A', 'x');";
        String plan = "INSERT INTO plans (id, name, created_by, is_default) VALUES (1, 'P', 1, true);";
        String seeded = user + plan;
        String transaction = "INSERT INTO transactions "
                + "(id, plan_id, created_by, amount, description, type, start_date, external_id) "
                + "VALUES (%d, 1, 1, %s, 'T', 'DEBIT', '2026-01-01', %s);";

        assertThatThrownBy(() -> migrateScratchDatabase("15", user + "UPDATE users SET name = NULL", jdbc -> {}))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("V16 precondition failed: 1 users have a null email, name or password");
        assertThatThrownBy(() -> migrateScratchDatabase(
                        "15",
                        user + "INSERT INTO users (id, email, name, password) VALUES (2, 'a@b.c', 'B', 'x')",
                        jdbc -> {}))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("V16 precondition failed: 1 user e-mails are registered more than once");
        assertThatThrownBy(() ->
                        migrateScratchDatabase("15", seeded + transaction.formatted(1, "0.00", "NULL"), jdbc -> {}))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("V16 precondition failed: 1 transactions have an amount that is not positive");
        assertThatThrownBy(() -> migrateScratchDatabase(
                        "15",
                        seeded + transaction.formatted(1, "5.00", "'dup'") + transaction.formatted(2, "5.00", "'dup'"),
                        jdbc -> {}))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("V16 precondition failed: 1 imported references appear more than once in a plan");
    }

    @Test
    void hardeningMigrationKeepsCleanDataAndRenamesTheReference() {
        String seed = "INSERT INTO users (id, email, name, password) VALUES (1, 'a@b.c', 'A', 'x');"
                + "INSERT INTO plans (id, name, created_by, is_default) VALUES (1, 'P', 1, true);"
                + "INSERT INTO transactions "
                + "(id, plan_id, created_by, amount, description, type, start_date, external_id) "
                + "VALUES (1, 1, 1, 5.00, 'T', 'DEBIT', '2026-01-01', 'bank-1');";

        migrateScratchDatabase(
                "15",
                seed,
                scratch -> assertThat(scratch.queryForObject("SELECT source_ref FROM transactions", String.class))
                        .isEqualTo("bank-1"));
    }

    @Test
    void droppingPercentAbortsWhileAStoredRowUsesIt() {
        String seeded = "INSERT INTO users (id, email, name, password) VALUES (1, 'a@b.c', 'A', 'x');"
                + "INSERT INTO plans (id, name, created_by, is_default) VALUES (1, 'P', 1, true);"
                + "INSERT INTO transactions (id, plan_id, created_by, amount, description, type, start_date, split_mode) "
                + "VALUES (1, 1, 1, 5.00, 'T', 'DEBIT', '2026-01-01', '%s');";

        assertThatThrownBy(() -> migrateScratchDatabase("18", seeded.formatted("PERCENT"), jdbc -> {}))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("V19 precondition failed: 1 rows use the PERCENT split mode");
        migrateScratchDatabase(
                "18",
                seeded.formatted("EXACT"),
                scratch -> assertThat(scratch.queryForObject("SELECT split_mode FROM transactions", String.class))
                        .isEqualTo("EXACT"));
    }

    @Test
    void lowercasingEmailsAbortsOnACollisionAndRewritesOtherwise() {
        String users = "INSERT INTO users (id, email, name, password) VALUES (1, 'Guest@X.com', 'A', 'x'), "
                + "(2, 'other@x.com', 'B', 'x');";
        String plan = "INSERT INTO plans (id, name, created_by, is_default) VALUES (1, 'P', 1, true);";
        String invitation = "INSERT INTO plan_invitations (plan_id, role, type, email, token, status, invited_by) "
                + "VALUES (1, 'VIEWER', 'EMAIL', '%s', '%s', 'PENDING', 1);";

        assertThatThrownBy(() -> migrateScratchDatabase(
                        "19",
                        users + "INSERT INTO users (id, email, name, password) VALUES (3, 'guest@x.com ', 'C', 'x')",
                        jdbc -> {}))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("V20 precondition failed: 1 user e-mails collide");
        assertThatThrownBy(() -> migrateScratchDatabase(
                        "19",
                        users + plan + invitation.formatted("A@x.com", "t1") + invitation.formatted("a@X.com", "t2"),
                        jdbc -> {}))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("V20 precondition failed: 1 pending invitations collide");
        migrateScratchDatabase("19", users + plan + invitation.formatted("A@X.com", "t1"), scratch -> {
            assertThat(scratch.queryForList("SELECT email FROM users ORDER BY id", String.class))
                    .containsExactly("guest@x.com", "other@x.com");
            assertThat(scratch.queryForObject("SELECT email FROM plan_invitations", String.class))
                    .isEqualTo("a@x.com");
        });
    }

    @Test
    void thePercentSplitModeIsRejectedByTheDatabase() {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);

        assertThatThrownBy(() -> new JdbcTemplate(dataSource)
                        .update(
                                "INSERT INTO transactions (plan_id, created_by, amount, description, type, start_date, split_mode, confirmation) "
                                        + "VALUES (?, ?, 5.00, 'T', 'DEBIT', '2026-01-01', 'PERCENT', 'BY_DATE')",
                                plan.getId(),
                                owner.getId()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void renameMigrationAbortsWhenTransactionsAlreadyExists() {
        assertThatThrownBy(() -> migrateScratchDatabaseAfter("CREATE TABLE public.transactions (id bigint)"))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("V13 precondition failed: transactions or categories already exists");
    }

    @Test
    void renameMigrationAbortsWhenTheOldTablesAreMissing() {
        assertThatThrownBy(() ->
                        migrateScratchDatabaseAfter("ALTER TABLE public.financial_transactions RENAME TO ledger_rows"))
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining(
                        "V13 precondition failed: financial_transactions and financial_transaction_categories must exist");
    }

    private static final String V22_SEED =
            "INSERT INTO users (id, email, name, password) VALUES (1, 'a@b.c', 'A', 'x');"
                    + "INSERT INTO plans (id, name, created_by, is_default) VALUES (1, 'P', 1, true);"
                    + "INSERT INTO recurrence_definitions (id, plan_id, created_by, series_id, type, amount, description, "
                    + "mode, recurrence_interval, start_date) "
                    + "VALUES (1, 1, 1, 'series-1', 'DEBIT', 200.00, 'Rent', 'RECURRING', 'MONTHLY', '2026-01-20');"
                    + "INSERT INTO categories (id, plan_id, type, description) VALUES (1, 1, 'DEBIT', 'Housing');"
                    + "INSERT INTO transactions (id, plan_id, created_by, category_id, amount, description, type, "
                    + "start_date, split_mode, series_id, recurrence_definition_id) VALUES "
                    + "(1, 1, 1, 1, 200.00, 'Rent', 'DEBIT', '2026-01-20', 'EQUAL', 'series-1', 1), "
                    + "(2, 1, 1, 1, 200.00, 'Rent', 'DEBIT', '2999-01-20', 'EQUAL', 'series-1', 1);"
                    + "INSERT INTO transaction_participants (transaction_id, member_user_id, share_amount) "
                    + "VALUES (1, 1, 200.00), (2, 1, 200.00);";

    @Test
    void v23LeavesExistingDataByDate() {
        migrateScratchDatabase("22", V22_SEED, scratch -> {
            assertThat(scratch.queryForList("SELECT requires_confirmation FROM recurrence_definitions", Boolean.class))
                    .containsExactly(false);
            assertThat(scratch.queryForList("SELECT confirmation FROM transactions ORDER BY id", String.class))
                    .containsExactly("BY_DATE", "BY_DATE");
        });
    }

    @Test
    void v23KeepsExistingValues() {
        migrateScratchDatabase("22", V22_SEED, scratch -> {
            Map<String, Object> first = scratch.queryForMap(
                    "SELECT amount, start_date::text AS start_date, category_id FROM transactions WHERE id = 1");
            assertThat(first)
                    .containsEntry("amount", new BigDecimal("200.00"))
                    .containsEntry("start_date", "2026-01-20")
                    .containsEntry("category_id", 1L);
            assertThat(scratch.queryForList(
                            "SELECT share_amount FROM transaction_participants ORDER BY transaction_id",
                            BigDecimal.class))
                    .containsExactly(new BigDecimal("200.00"), new BigDecimal("200.00"));
        });
    }

    @Test
    void v24SlotsExistingOccurrencesOnTheirDate() {
        String oneOff = "INSERT INTO transactions (id, plan_id, created_by, amount, description, type, start_date, "
                + "split_mode) VALUES (3, 1, 1, 50.00, 'Dentist', 'DEBIT', '2026-02-03', 'EQUAL');";
        migrateScratchDatabase(
                "22",
                V22_SEED + oneOff,
                scratch -> assertThat(scratch.queryForList(
                                "SELECT coalesce(scheduled_date::text, 'none') FROM transactions ORDER BY id",
                                String.class))
                        .containsExactly("2026-01-20", "2999-01-20", "none"));
    }

    @Test
    void ruleRevisionResetsExistingDeletions() {
        String seed = "INSERT INTO users (id, email, name, password) VALUES (1, 'a@b.c', 'A', 'x');"
                + "INSERT INTO plans (id, name, created_by, is_default) VALUES (1, 'P', 1, true);"
                + "INSERT INTO recurrence_definitions (id, plan_id, created_by, series_id, type, amount, description, "
                + "mode, recurrence_interval, start_date, end_date, requires_confirmation) "
                + "VALUES (1, 1, 1, 'series-1', 'DEBIT', 80.00, 'Gym', 'RECURRING', 'MONTHLY', '2026-01-15', "
                + "'2026-05-15', false);"
                + "INSERT INTO transaction_deletions (id, plan_id, deleted_at, kind, scope, recurrence_definition_id, "
                + "definition_version, exception_date, definition_trashed) VALUES "
                + "(1, 1, now(), 'SERIES', 'THIS_ONE', 1, 3, '2026-03-15', false), "
                + "(2, 1, now(), 'SERIES', 'THIS_AND_FOLLOWING', 1, 3, null, false);";

        migrateScratchDatabase("27", seed, scratch -> {
            assertThat(scratch.queryForMap("SELECT is_nullable, column_default FROM information_schema.columns "
                            + "WHERE table_name = 'recurrence_definitions' AND column_name = 'rule_revision'"))
                    .containsEntry("is_nullable", "NO")
                    .containsEntry("column_default", "0");
            assertThat(scratch.queryForObject("SELECT rule_revision FROM recurrence_definitions", Long.class))
                    .isZero();
            assertThat(scratch.queryForList("SELECT definition_version FROM transaction_deletions", Long.class))
                    .containsOnly(0L);
            // A tail deletion takes the end its series has now; an "only this" one has no cut.
            assertThat(scratch.queryForObject(
                            "SELECT cut_end_date::text FROM transaction_deletions WHERE id = 2", String.class))
                    .isEqualTo("2026-05-15");
            assertThat(scratch.queryForObject(
                            "SELECT cut_end_date::text FROM transaction_deletions WHERE id = 1", String.class))
                    .isNull();
        });
    }

    @Test
    void recurrenceDayOfMonthIsFilledAndBounded() {
        String seed = "INSERT INTO users (id, email, name, password) VALUES (1, 'a@b.c', 'A', 'x');"
                + "INSERT INTO plans (id, name, created_by, is_default) VALUES (1, 'P', 1, true);"
                + "INSERT INTO recurrence_definitions (id, plan_id, created_by, series_id, type, amount, description, "
                + "mode, recurrence_interval, start_date, requires_confirmation) "
                + "VALUES (1, 1, 1, 'series-1', 'DEBIT', 80.00, 'Gym', 'RECURRING', 'MONTHLY', '2026-03-16', false);";

        migrateScratchDatabase("29", seed, scratch -> {
            assertThat(scratch.queryForObject("SELECT day_of_month FROM recurrence_definitions", Integer.class))
                    .isEqualTo(16);
            for (int day : new int[] {0, 32}) {
                assertThatThrownBy(() -> scratch.update("UPDATE recurrence_definitions SET day_of_month = ?", day))
                        .isInstanceOf(DataIntegrityViolationException.class)
                        .hasMessageContaining("ck_recurrence_definitions_day_of_month");
            }
        });
    }

    /**
     * Builds a scratch database up to V12, applies {@code tamper}, then runs the rest of the chain.
     * The scratch database lives in the same container and is dropped afterwards.
     */
    private void migrateScratchDatabaseAfter(String tamper) {
        migrateScratchDatabase("12", tamper, jdbc -> {});
    }

    /**
     * Builds a scratch database up to {@code target}, applies {@code tamper}, runs the rest of the chain and
     * hands the migrated database to {@code verify}. The scratch database is dropped afterwards.
     */
    private void migrateScratchDatabase(String target, String tamper, Consumer<JdbcTemplate> verify) {
        JdbcTemplate admin = new JdbcTemplate(dataSource);
        admin.execute("DROP DATABASE IF EXISTS " + SCRATCH_DATABASE);
        admin.execute("CREATE DATABASE " + SCRATCH_DATABASE);
        String url = postgres.getJdbcUrl().replace("/" + postgres.getDatabaseName(), "/" + SCRATCH_DATABASE);
        try {
            Flyway.configure()
                    .dataSource(url, postgres.getUsername(), postgres.getPassword())
                    .target(target)
                    .load()
                    .migrate();
            JdbcTemplate scratch =
                    new JdbcTemplate(new DriverManagerDataSource(url, postgres.getUsername(), postgres.getPassword()));
            scratch.execute(tamper);
            Flyway.configure()
                    .dataSource(url, postgres.getUsername(), postgres.getPassword())
                    .load()
                    .migrate();
            verify.accept(scratch);
        } finally {
            admin.execute("DROP DATABASE IF EXISTS " + SCRATCH_DATABASE + " WITH (FORCE)");
        }
    }

    private static List<String> namesOf(JdbcTemplate jdbc, String sql) {
        return jdbc.queryForList(sql, String.class);
    }

    private static Long insertLegacyCategory(JdbcTemplate jdbc, Plan plan, String description) {
        return jdbc.queryForObject(
                "INSERT INTO categories (plan_id, type, description, spending_limit) "
                        + "VALUES (?, 'DEBIT', ?, 400.00) RETURNING id",
                Long.class,
                plan.getId(),
                description);
    }

    private static void insertMemberLimit(JdbcTemplate jdbc, Long categoryId, Long memberId, String amount) {
        jdbc.update(
                "INSERT INTO category_member_limits (category_id, member_user_id, amount) VALUES (?, ?, ?::numeric)",
                categoryId,
                memberId,
                amount);
    }

    private List<String> migrationVersionsOnDisk() throws IOException {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath*:db/migration/V*.sql");
        return Arrays.stream(resources)
                .map(Resource::getFilename)
                .map(MIGRATION_FILE_PATTERN::matcher)
                .filter(Matcher::matches)
                .map(m -> m.group(1).replace('_', '.'))
                .sorted(Comparator.comparingDouble(Double::parseDouble))
                .collect(Collectors.toList());
    }

    private static void insertTransaction(JdbcTemplate jdbc, Plan plan, User owner, String amount, String sourceRef) {
        jdbc.update(
                "INSERT INTO transactions (plan_id, created_by, amount, description, type, start_date, source_ref, confirmation) "
                        + "VALUES (?, ?, ?::numeric, 'T', 'DEBIT', '2026-01-01', ?, 'BY_DATE')",
                plan.getId(),
                owner.getId(),
                amount,
                sourceRef);
    }
}
