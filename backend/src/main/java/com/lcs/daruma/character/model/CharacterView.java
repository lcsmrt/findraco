package com.lcs.daruma.character.model;

import com.lcs.daruma.profile.model.Animal;
import java.time.ZoneId;

/** What a read answers from: the facts loaded, the state derived from them, the companion's animal and the zone. */
public record CharacterView(CharacterInput input, CharacterState state, Animal animal, ZoneId zone) {}
