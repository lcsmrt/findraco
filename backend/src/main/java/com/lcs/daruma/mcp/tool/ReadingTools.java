package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.reading.model.KnowledgeArea;
import com.lcs.daruma.reading.model.RecordReadingCommand;
import com.lcs.daruma.reading.model.SaveBookCommand;
import com.lcs.daruma.reading.response.BookResponse;
import com.lcs.daruma.reading.response.ReadingRecordedResponse;
import com.lcs.daruma.reading.service.ReadingService;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** The books and the pages read: how Claude builds the reading history. */
@Component
public class ReadingTools implements DarumaToolSet {

    private static final String BOOK_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"titulo\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":200},"
            + "\"autor\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":120},"
            + "\"paginas\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":5000,\"description\":\"O total de páginas "
            + "do livro.\"},"
            + "\"area\":{\"type\":\"string\",\"enum\":[" + areas() + "],\"description\":\"A área do conhecimento.\"},"
            + "\"genero\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":60,\"description\":\"O gênero; o livro "
            + "precisa de gênero ou de dificuldade.\"},"
            + "\"dificuldade\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":5,\"description\":\"De 1 (leve) a 5 "
            + "(denso).\"},"
            + "\"id\":{\"type\":\"integer\",\"description\":\"O id de um livro já cadastrado, para corrigi-lo.\"}},"
            + "\"required\":[\"titulo\",\"autor\",\"paginas\",\"area\"],\"additionalProperties\":false}";

    private static final String READING_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"livro\":{\"type\":\"integer\",\"description\":\"O id do livro cadastrado.\"},"
            + "\"paginas\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":2000,\"description\":\"As páginas lidas.\"},"
            + "\"dia\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"AAAA-MM-DD; sem ele vale o dia de "
            + "jogo de hoje.\"},"
            + "\"chave\":{\"type\":\"string\",\"maxLength\":64,\"description\":\"UUID novo para cada leitura; mandar "
            + "a mesma chave de novo corrige aquela leitura em vez de somar outra.\"}},"
            + "\"required\":[\"livro\",\"paginas\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final ReadingService reading;

    public ReadingTools(DarumaToolRunner runner, ReadingService reading) {
        this.runner = runner;
        this.reading = reading;
    }

    private static String areas() {
        return Arrays.stream(KnowledgeArea.values())
                .map(area -> "\"" + area.name().toLowerCase(Locale.ROOT) + "\"")
                .collect(Collectors.joining(","));
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "cadastrar_livro",
                        DarumaTool.WRITE,
                        "Cadastrar livro",
                        "Cadastra um livro com título, autor, total de páginas, área do conhecimento e gênero ou "
                                + "dificuldade. Responde o id, que as leituras usam. Com 'id' corrige um livro já "
                                + "cadastrado.",
                        false,
                        BOOK_SCHEMA,
                        arguments -> runner.run("cadastrar_livro", player -> {
                            BookResponse book = reading.saveBook(
                                    player,
                                    new SaveBookCommand(
                                            arguments.get("id") == null
                                                    ? null
                                                    : DarumaToolArguments.requiredId(arguments, "id"),
                                            DarumaToolArguments.requiredString(arguments, "titulo"),
                                            DarumaToolArguments.requiredString(arguments, "autor"),
                                            DarumaToolArguments.requiredInteger(arguments, "paginas", 1, 5000),
                                            DarumaToolArguments.requiredString(arguments, "area"),
                                            DarumaToolArguments.string(arguments, "genero"),
                                            DarumaToolArguments.integer(arguments, "dificuldade", 1, 5)));
                            return new McpNarratedResponse<>(book, DarumaNarration.book(book));
                        })),
                new DarumaTool(
                        "registrar_leitura",
                        DarumaTool.WRITE,
                        "Registrar leitura",
                        "Registra as páginas lidas de um livro cadastrado em um dia. Um dia com pelo menos uma "
                                + "página conta como dia de leitura. Mande uma 'chave' nova por leitura; a resposta "
                                + "a traz, e mandá-la de novo corrige aquela leitura.",
                        false,
                        READING_SCHEMA,
                        arguments -> runner.run("registrar_leitura", player -> {
                            ReadingRecordedResponse recorded = reading.record(
                                    player,
                                    new RecordReadingCommand(
                                            DarumaToolArguments.requiredId(arguments, "livro"),
                                            DarumaToolArguments.requiredInteger(arguments, "paginas", 1, 2000),
                                            DarumaToolArguments.date(arguments, "dia"),
                                            DarumaToolArguments.key(arguments),
                                            null,
                                            NightSource.MCP));
                            return new McpNarratedResponse<>(recorded, DarumaNarration.reading(recorded));
                        })));
    }
}
