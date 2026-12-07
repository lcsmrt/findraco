package com.lcs.daruma.character.model;

import com.lcs.daruma.profile.model.Sex;
import java.time.LocalDate;

/** What the rulers need to know about the player; either may be missing. */
public record ProfileInput(LocalDate birthDate, Sex sex) {}
