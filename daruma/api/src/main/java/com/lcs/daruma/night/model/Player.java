package com.lcs.daruma.night.model;

import java.time.ZoneId;

/**
 * A Daruma player: identified by the issuer and subject of the token, never by a findraco user id. {@code zone} is
 * the zone of the last write, {@code maxLevel} the highest level ever reached (the one stored derivative).
 */
public record Player(long id, String issuer, String subject, ZoneId zone, int maxLevel) {}
