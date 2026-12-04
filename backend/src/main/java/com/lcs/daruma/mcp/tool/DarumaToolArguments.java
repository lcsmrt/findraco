package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.exception.DarumaMcpExceptions;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** Reads the arguments of a tool call, with the message Claude needs to fix a wrong one. */
final class DarumaToolArguments {

    private DarumaToolArguments() {}

    /** A date argument as AAAA-MM-DD; null when absent. */
    static @Nullable LocalDate date(Map<String, Object> arguments, String name) {
        Object value = arguments.get(name);
        if (value == null) {
            return null;
        }
        if (value instanceof String text) {
            try {
                return LocalDate.parse(text.strip());
            } catch (DateTimeParseException exception) {
                throw invalidDate(name);
            }
        }
        throw invalidDate(name);
    }

    static LocalDate requiredDate(Map<String, Object> arguments, String name) {
        LocalDate date = date(arguments, name);
        if (date == null) {
            throw invalidDate(name);
        }
        return date;
    }

    static long requiredId(Map<String, Object> arguments, String name) {
        if (arguments.get(name) instanceof Number number && number.longValue() == number.doubleValue()) {
            return number.longValue();
        }
        throw new DarumaMcpExceptions.InvalidArgumentException(name, "Identificador inválido.");
    }

    private static DarumaMcpExceptions.InvalidArgumentException invalidDate(String name) {
        return new DarumaMcpExceptions.InvalidArgumentException(name, "Data inválida: use AAAA-MM-DD.");
    }
}
