package com.lcs.daruma.character.model;

/** Why an attribute has no level: the profile lacks data, no ruler set was done, or no VO2max was recorded. */
public enum LevelMissing {
    PROFILE,
    RULER_SET,
    VO2MAX
}
