package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.RecordKind;
import java.time.LocalDate;

/** A personal best with the day it happened. */
public record RecordResponse(RecordKind kind, String label, double value, String unit, LocalDate date) {}
