package com.lcs.daruma.pause.response;

import java.time.LocalDate;

/**
 * What cancelling a pause did: {@code removed} when it had not started and is gone, otherwise it ended on {@code
 * lastNight}, the current night.
 */
public record CancelPauseResponse(long id, LocalDate firstNight, LocalDate lastNight, boolean removed) {}
