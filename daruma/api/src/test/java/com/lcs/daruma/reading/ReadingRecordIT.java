package com.lcs.daruma.reading;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.model.ReadingInput;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.reading.controller.ReadingRoutes;
import com.lcs.daruma.reading.model.RecordReadingCommand;
import com.lcs.daruma.reading.model.SaveBookCommand;
import com.lcs.daruma.reading.response.BookResponse;
import com.lcs.daruma.reading.service.ReadingService;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;

/** Books and the pages read of them. */
class ReadingRecordIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-reading";

    @Autowired
    private ReadingService reading;

    private static PlayerRef ref() {
        return new PlayerRef(ISSUER, PLAYER);
    }

    private JsonNode call(String tool, Map<String, Object> arguments) throws Exception {
        return mcpClient(PLAYER, READ_WRITE).callJson(tool, arguments);
    }

    private static Map<String, Object> meditations() {
        return Map.of(
                "titulo",
                "Meditações",
                "autor",
                "Marco Aurélio",
                "paginas",
                320,
                "area",
                "filosofia",
                "genero",
                "Estoicismo");
    }

    @Test
    void bookIsStored() throws Exception {
        JsonNode created = call("cadastrar_livro", meditations());
        long id = created.path("result").path("id").asLong();
        Map<String, Object> corrected = new java.util.HashMap<>(meditations());
        corrected.put("id", id);
        corrected.put("paginas", 336);

        call("cadastrar_livro", corrected);

        assertThat(created.path("narracao").asString())
                .isEqualTo("Livro \"Meditações\" (Marco Aurélio, 320 páginas) salvo com o id " + id + ".");
        assertThat(darumaJdbc
                        .sql("SELECT title || ' | ' || author || ' | ' || total_pages || ' | ' || area || ' | ' "
                                + "|| genre FROM books")
                        .query(String.class)
                        .list())
                .containsExactly("Meditações | Marco Aurélio | 336 | FILOSOFIA | Estoicismo");
    }

    @Test
    void bookWithoutGenreOrDifficultyOrUnknownAreaIsRefused() throws Exception {
        assertThatThrownBy(() -> reading.saveBook(
                        ref(), new SaveBookCommand(null, "Livro", "Autor", 100, "filosofia", null, null)))
                .isInstanceOfSatisfying(InvalidValueException.class, exception -> {
                    assertThat(exception.field()).isEqualTo("genero");
                    assertThat(exception.status().value()).isEqualTo(422);
                });
        assertThatThrownBy(() -> reading.saveBook(
                        ref(), new SaveBookCommand(null, "Livro", "Autor", 100, "esoterismo", "Misticismo", null)))
                .isInstanceOfSatisfying(
                        InvalidValueException.class,
                        exception -> assertThat(exception.field()).isEqualTo("area"));
        JsonNode viaClaude = mcpClient(PLAYER, READ_WRITE)
                .callTool(
                        "cadastrar_livro", Map.of("titulo", "Livro", "autor", "Autor", "paginas", 100, "area", "arte"));

        assertThat(errorText(viaClaude)).isEqualTo("Informe o gênero ou a dificuldade do livro.");
        assertThat(count("books")).isZero();
    }

    @Test
    void readingStoredForTheGameDay() throws Exception {
        BookResponse book = reading.saveBook(
                ref(), new SaveBookCommand(null, "Meditações", "Marco Aurélio", 320, "Filosofia", null, 3));
        // 03:59 on the 8th is still the game day of the 7th.
        var beforeRollover =
                ZonedDateTime.of(2026, 12, 8, 3, 59, 0, 0, PlayerZones.DEFAULT).toInstant();

        var recorded = reading.record(
                ref(), new RecordReadingCommand(book.id(), 12, null, null, null, NightSource.MCP), beforeRollover);
        JsonNode viaClaude = call(
                "registrar_leitura", Map.of("livro", book.id(), "paginas", 1, "dia", "2026-11-20", "chave", "r-1"));

        assertThat(recorded.day()).isEqualTo(LocalDate.of(2026, 12, 7));
        assertThat(reading.readingsOf(player(PLAYER)))
                .extracting(ReadingInput::key, ReadingInput::day, ReadingInput::bookId, ReadingInput::pages)
                .containsExactly(
                        tuple("r-1", LocalDate.of(2026, 11, 20), book.id(), 1),
                        tuple(recorded.key(), LocalDate.of(2026, 12, 7), book.id(), 12));
        assertThat(viaClaude.path("narracao").asString())
                .isEqualTo("Leitura de 20/11 registrada: 1 página de \"Meditações\". "
                        + "Para corrigir essa leitura, mande de novo com a chave r-1.");
        assertThat(count("reading_facts")).isEqualTo(2);
    }

    @Test
    void sameKeyCorrectsTheReading() throws Exception {
        BookResponse book = reading.saveBook(
                ref(), new SaveBookCommand(null, "Meditações", "Marco Aurélio", 320, "Filosofia", "Estoicismo", null));

        call("registrar_leitura", Map.of("livro", book.id(), "paginas", 10, "dia", "2026-11-20", "chave", "r-1"));
        call("registrar_leitura", Map.of("livro", book.id(), "paginas", 15, "dia", "2026-11-20", "chave", "r-1"));

        assertThat(reading.readingsOf(player(PLAYER)))
                .extracting(ReadingInput::key, ReadingInput::day, ReadingInput::bookId, ReadingInput::pages)
                .containsExactly(tuple("r-1", LocalDate.of(2026, 11, 20), book.id(), 15));
        assertThat(count("reading_facts")).isEqualTo(2);
    }

    @Test
    void unknownBookIsRefused() throws Exception {
        long other = reading.saveBook(
                        new PlayerRef(ISSUER, "player-someone-else"),
                        new SaveBookCommand(null, "Dele", "Outro", 100, "Arte", "Ensaio", null))
                .id();

        JsonNode missing =
                mcpClient(PLAYER, READ_WRITE).callTool("registrar_leitura", Map.of("livro", 99999, "paginas", 5));
        JsonNode notMine =
                mcpClient(PLAYER, READ_WRITE).callTool("registrar_leitura", Map.of("livro", other, "paginas", 5));

        assertThat(errorText(missing)).isEqualTo("Livro não cadastrado.");
        assertThat(errorText(notMine)).isEqualTo("Livro não cadastrado.");
        assertThat(count("reading_facts")).isZero();
    }

    @Test
    void recordsAReadingOnTheGivenDay() throws Exception {
        BookResponse book = reading.saveBook(
                ref(), new SaveBookCommand(null, "Meditações", "Marco Aurélio", 320, "Filosofia", null, 3));

        mockMvc.perform(post(ReadingRoutes.READINGS)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                "{\"bookId\":" + book.id() + ",\"pages\":4,\"day\":\"2026-11-20\",\"key\":\"r-rest\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.key").value("r-rest"))
                .andExpect(jsonPath("$.day").value("2026-11-20"))
                .andExpect(jsonPath("$.bookId").value(book.id()))
                .andExpect(jsonPath("$.title").value("Meditações"))
                .andExpect(jsonPath("$.pages").value(4));
        mockMvc.perform(post(ReadingRoutes.READINGS)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":" + book.id() + ",\"pages\":2001}"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("pages"));

        assertThat(reading.readingsOf(player(PLAYER)))
                .extracting(ReadingInput::key, ReadingInput::day, ReadingInput::pages)
                .containsExactly(tuple("r-rest", LocalDate.of(2026, 11, 20), 4));
        assertThat(count("reading_facts WHERE source = 'pwa'")).isOne();
    }
}
