package com.lcs.daruma.character.model;

import java.time.LocalDate;

/** An effective VO2max measurement and where it came from (lab, watch, cooper). */
public record Vo2Input(LocalDate day, double value, String source) {}
