package com.lcs.daruma.reading.service;

import com.lcs.daruma.character.model.BookInput;
import com.lcs.daruma.character.model.ReadingInput;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.reading.exception.ReadingExceptions;
import com.lcs.daruma.reading.model.KnowledgeArea;
import com.lcs.daruma.reading.model.RecordReadingCommand;
import com.lcs.daruma.reading.model.SaveBookCommand;
import com.lcs.daruma.reading.repository.ReadingRepository;
import com.lcs.daruma.reading.response.BookResponse;
import com.lcs.daruma.reading.response.ReadingRecordedResponse;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.error.FutureDayException;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * The books and the pages read. A book needs a knowledge area and a genre or a difficulty; a reading needs a book of
 * the player and at least one page, and sending its key again corrects it.
 */
@Service
public class ReadingService {

    private static final int KEY_MAX = 64;
    private static final int TITLE_MAX = 200;
    private static final int AUTHOR_MAX = 120;
    private static final int GENRE_MAX = 60;
    private static final int PAGES_MAX = 5000;
    private static final int READ_MAX = 2000;

    private final PlayerService players;
    private final ReadingRepository readings;
    private final Clock clock;

    public ReadingService(PlayerService players, ReadingRepository readings, Clock clock) {
        this.players = players;
        this.readings = readings;
        this.clock = clock;
    }

    /** Creates the book, or updates the one named by the id. */
    @DarumaTransactional
    public BookResponse saveBook(PlayerRef ref, SaveBookCommand command) {
        String title = text("titulo", command.title(), TITLE_MAX);
        String author = text("autor", command.author(), AUTHOR_MAX);
        String genre = command.genre() == null ? null : text("genero", command.genre(), GENRE_MAX);
        Integer difficulty = command.difficulty();
        if (genre == null && difficulty == null) {
            throw new InvalidValueException("genero", "Informe o gênero ou a dificuldade do livro.");
        }
        if (difficulty != null && (difficulty < 1 || difficulty > 5)) {
            throw new InvalidValueException("dificuldade", "A dificuldade vai de 1 a 5.");
        }
        if (command.totalPages() < 1 || command.totalPages() > PAGES_MAX) {
            throw new InvalidValueException("paginas", "O livro deve ter de 1 a " + PAGES_MAX + " páginas.");
        }
        KnowledgeArea area = KnowledgeArea.parse(command.area())
                .orElseThrow(() -> new InvalidValueException("area", "Área inválida: " + command.area() + "."));
        Instant now = clock.instant();
        Player player = players.lockForWrite(ref, null, now);
        long id;
        if (command.id() == null) {
            id = readings.insertBook(player.id(), title, author, command.totalPages(), area, genre, difficulty, now);
        } else {
            id = command.id();
            if (!readings.updateBook(player.id(), id, title, author, command.totalPages(), area, genre, difficulty)) {
                throw new ReadingExceptions.BookNotFoundException();
            }
        }
        return readings.book(player.id(), id).orElseThrow();
    }

    @DarumaTransactional
    public ReadingRecordedResponse record(PlayerRef ref, RecordReadingCommand command) {
        return record(ref, command, clock.instant());
    }

    @DarumaTransactional
    public ReadingRecordedResponse record(PlayerRef ref, RecordReadingCommand command, Instant now) {
        if (command.pages() < 1 || command.pages() > READ_MAX) {
            throw new InvalidValueException("paginas", "Informe de 1 a " + READ_MAX + " páginas.");
        }
        if (command.key() != null && (command.key().isBlank() || command.key().length() > KEY_MAX)) {
            throw new InvalidValueException("chave", "A chave deve ter de 1 a " + KEY_MAX + " caracteres.");
        }
        Player player = players.lockForWrite(ref, command.zone(), now);
        BookResponse book =
                readings.book(player.id(), command.bookId()).orElseThrow(ReadingExceptions.BookNotFoundException::new);
        LocalDate today = new NightClock(now, player.zone()).gameToday();
        LocalDate day = command.day() != null ? command.day() : today;
        if (day.isAfter(today)) {
            throw new FutureDayException();
        }
        String key = command.key() != null ? command.key() : UUID.randomUUID().toString();
        readings.insertReading(
                FactStamp.of(player.id(), key, now, player.zone(), command.source(), null),
                day,
                book.id(),
                command.pages());
        return new ReadingRecordedResponse(key, day, book.id(), book.title(), command.pages());
    }

    /** The books of the player: what the engine reads for Sabedoria. */
    @DarumaTransactional(readOnly = true)
    public List<BookInput> booksOf(long playerId) {
        return readings.books(playerId);
    }

    /** The effective reading of each key, oldest first. */
    @DarumaTransactional(readOnly = true)
    public List<ReadingInput> readingsOf(long playerId) {
        return readings.effective(playerId);
    }

    private static String text(String field, String value, int max) {
        String text = value.strip();
        if (text.isEmpty() || text.length() > max) {
            throw new InvalidValueException(field, "Use de 1 a " + max + " caracteres em '" + field + "'.");
        }
        return text;
    }
}
