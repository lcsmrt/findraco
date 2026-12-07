package com.lcs.daruma.character.model;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The status of the day: Energia (days of sleep), Fadiga and Estresse, each with whether Início shows it. The notice
 * is set when what Lucas reports diverges from the measured sleep.
 */
public record Status(
        EnergiaState energia,
        double fadiga,
        boolean fadigaShown,
        OptionalDouble estresse,
        boolean estresseShown,
        Optional<String> notice,
        FadigaSeries fadigaSeries) {}
