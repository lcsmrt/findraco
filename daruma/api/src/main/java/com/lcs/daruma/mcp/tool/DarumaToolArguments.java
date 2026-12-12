package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.exception.DarumaMcpExceptions;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** Reads the arguments of a tool call, with the message Claude needs to fix a wrong one. */
final class DarumaToolArguments {

    private static final int KEY_MAX = 64;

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

    /** A time of day as HH:mm; null when absent. */
    static @Nullable LocalTime time(Map<String, Object> arguments, String name) {
        Object value = arguments.get(name);
        if (value == null) {
            return null;
        }
        if (value instanceof String text) {
            try {
                return LocalTime.parse(text.strip());
            } catch (DateTimeParseException exception) {
                throw invalidTime(name);
            }
        }
        throw invalidTime(name);
    }

    static LocalTime requiredTime(Map<String, Object> arguments, String name) {
        LocalTime time = time(arguments, name);
        if (time == null) {
            throw invalidTime(name);
        }
        return time;
    }

    static @Nullable String string(Map<String, Object> arguments, String name) {
        Object value = arguments.get(name);
        if (value == null) {
            return null;
        }
        if (value instanceof String text && !text.isBlank()) {
            return text.strip();
        }
        throw new DarumaMcpExceptions.InvalidArgumentException(name, "Texto inválido em '" + name + "'.");
    }

    static String requiredString(Map<String, Object> arguments, String name) {
        String text = string(arguments, name);
        if (text == null) {
            throw new DarumaMcpExceptions.InvalidArgumentException(name, "Informe '" + name + "'.");
        }
        return text;
    }

    /** A whole number between {@code min} and {@code max}; null when absent. */
    static @Nullable Integer integer(Map<String, Object> arguments, String name, int min, int max) {
        Object value = arguments.get(name);
        if (value == null) {
            return null;
        }
        if (value instanceof Number number
                && number.doubleValue() == Math.rint(number.doubleValue())
                && number.doubleValue() >= min
                && number.doubleValue() <= max) {
            return number.intValue();
        }
        throw new DarumaMcpExceptions.InvalidArgumentException(
                name, "'" + name + "' deve ser um número inteiro de " + min + " a " + max + ".");
    }

    static int requiredInteger(Map<String, Object> arguments, String name, int min, int max) {
        Integer value = integer(arguments, name, min, max);
        if (value == null) {
            throw new DarumaMcpExceptions.InvalidArgumentException(name, "Informe '" + name + "'.");
        }
        return value;
    }

    /** A decimal number; null when absent. */
    static @Nullable Double decimal(Map<String, Object> arguments, String name) {
        Object value = arguments.get(name);
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        throw new DarumaMcpExceptions.InvalidArgumentException(name, "'" + name + "' deve ser um número.");
    }

    static double requiredDecimal(Map<String, Object> arguments, String name) {
        Double value = decimal(arguments, name);
        if (value == null) {
            throw new DarumaMcpExceptions.InvalidArgumentException(name, "Informe '" + name + "'.");
        }
        return value;
    }

    static long requiredId(Map<String, Object> arguments, String name) {
        if (arguments.get(name) instanceof Number number && number.longValue() == number.doubleValue()) {
            return number.longValue();
        }
        throw new DarumaMcpExceptions.InvalidArgumentException(name, "Identificador inválido.");
    }

    static boolean requiredBoolean(Map<String, Object> arguments, String name) {
        if (arguments.get(name) instanceof Boolean value) {
            return value;
        }
        throw new DarumaMcpExceptions.InvalidArgumentException(name, "'" + name + "' deve ser true ou false.");
    }

    /** A boolean argument; {@code null} when absent. */
    static @Nullable Boolean booleanOrNull(Map<String, Object> arguments, String name) {
        if (arguments.get(name) == null) {
            return null;
        }
        return requiredBoolean(arguments, name);
    }

    /** A boolean argument; {@code false} when absent. */
    static boolean booleanOrFalse(Map<String, Object> arguments, String name) {
        if (arguments.get(name) == null) {
            return false;
        }
        return requiredBoolean(arguments, name);
    }

    /** The items of an array argument, each an object; empty when absent. */
    static List<Map<String, Object>> objects(Map<String, Object> arguments, String name) {
        Object value = arguments.get(name);
        if (value == null) {
            return List.of();
        }
        if (value instanceof List<?> items) {
            List<Map<String, Object>> objects = new ArrayList<>();
            for (Object item : items) {
                if (!(item instanceof Map<?, ?> map)) {
                    throw invalidList(name);
                }
                Map<String, Object> typed = new java.util.LinkedHashMap<>();
                map.forEach((key, entry) -> typed.put(String.valueOf(key), entry));
                objects.add(typed);
            }
            return objects;
        }
        throw invalidList(name);
    }

    /** The idempotency key of a write: 1 to 64 characters; null when absent. */
    static @Nullable String key(Map<String, Object> arguments) {
        Object value = arguments.get("chave");
        if (value == null) {
            return null;
        }
        if (value instanceof String text && !text.isBlank() && text.length() <= KEY_MAX) {
            return text;
        }
        throw new DarumaMcpExceptions.InvalidArgumentException(
                "chave", "A chave deve ter de 1 a " + KEY_MAX + " caracteres.");
    }

    private static DarumaMcpExceptions.InvalidArgumentException invalidDate(String name) {
        return new DarumaMcpExceptions.InvalidArgumentException(name, "Data inválida: use AAAA-MM-DD.");
    }

    private static DarumaMcpExceptions.InvalidArgumentException invalidTime(String name) {
        return new DarumaMcpExceptions.InvalidArgumentException(name, "Horário inválido: use HH:mm.");
    }

    private static DarumaMcpExceptions.InvalidArgumentException invalidList(String name) {
        return new DarumaMcpExceptions.InvalidArgumentException(name, "'" + name + "' deve ser uma lista de objetos.");
    }
}
