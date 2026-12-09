package com.lcs.daruma.support;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.bff.fake.FakeAccount;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.PlayerZones;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import tools.jackson.databind.JsonNode;

/**
 * What the Daruma ITs share: the web's session of a player and the connector's access tokens as the account signs
 * them (a Daruma player is only the account as issuer and a subject), and direct access to schema {@code daruma} for
 * seeding and counting rows.
 */
public abstract class AbstractDarumaIT extends AbstractIntegrationTest {

    protected static final FakeAccount ACCOUNT = DarumaTokens.ACCOUNT;
    public static final String ISSUER = DarumaTokens.ISSUER;
    public static final String MCP_AUDIENCE = DarumaTokens.MCP_AUDIENCE;
    public static final List<String> READ_WRITE = DarumaTokens.READ_WRITE;

    @Autowired
    private SessionRepository<? extends Session> sessions;

    @Autowired
    private Clock clock;

    @Autowired
    @Qualifier("daruma")
    protected JdbcClient darumaJdbc;

    /** The game day now, in the default zone: what a request without a zone header is judged by. */
    protected LocalDate gameToday() {
        return new NightClock(clock.instant(), PlayerZones.DEFAULT).gameToday();
    }

    protected String token(String subject, String audience, List<String> scopes) {
        return DarumaTokens.token(subject, audience, scopes);
    }

    /** Claude as the player {@code subject}: a client of Daruma's MCP endpoint with a token of the given scopes. */
    protected McpClient mcpClient(String subject, List<String> scopes) {
        return new McpClient(mockMvc, token(subject, MCP_AUDIENCE, scopes), "/daruma/mcp");
    }

    /** Signs a request in as the Daruma player {@code subject}: the web's session, with its CSRF token. */
    protected RequestPostProcessor asPlayer(String subject) {
        return TestSessions.asPlayer(sessions, subject);
    }

    /** The player row of (ISSUER, subject), created when missing, and its id. */
    protected long player(String subject) {
        darumaJdbc
                .sql("INSERT INTO players (issuer, subject, created_at) VALUES (:issuer, :subject, now()) "
                        + "ON CONFLICT DO NOTHING")
                .param("issuer", ISSUER)
                .param("subject", subject)
                .update();
        return darumaJdbc
                .sql("SELECT id FROM players WHERE issuer = :issuer AND subject = :subject")
                .param("issuer", ISSUER)
                .param("subject", subject)
                .query(Long.class)
                .single();
    }

    /** Stores a fact as the app would have, with the instant and zone it was recorded in. */
    protected void fact(long playerId, LocalDate night, String result, Instant recordedAt, String zone) {
        darumaJdbc
                .sql("INSERT INTO night_facts (player_id, habit, night, result, recorded_at, time_zone, "
                        + "schema_version, rules_version, source) "
                        + "VALUES (:player, 'sleep', :night, :result, :at, :zone, 1, 1, 'pwa')")
                .param("player", playerId)
                .param("night", night)
                .param("result", result)
                .param("at", recordedAt.atOffset(ZoneOffset.UTC))
                .param("zone", zone)
                .update();
    }

    /** The text of a tool result that is an error; fails when it is not one. */
    protected static String errorText(JsonNode result) {
        assertThat(result.path("isError").asBoolean())
                .as("isError of %s", result)
                .isTrue();
        return result.path("content").path(0).path("text").asString();
    }

    protected long count(String table) {
        return darumaJdbc.sql("SELECT count(*) FROM " + table).query(Long.class).single();
    }
}
