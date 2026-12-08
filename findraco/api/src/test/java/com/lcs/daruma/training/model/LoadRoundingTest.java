package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LoadRoundingTest {

    @Test
    void roundsDownToAMultipleOfTwoAndAHalfNeverBelowZero() {
        assertThat(LoadRounding.down(20.625)).isEqualTo(20.0);
        assertThat(LoadRounding.down(7.5)).isEqualTo(7.5);
        assertThat(LoadRounding.down(4.99)).isEqualTo(2.5);
        assertThat(LoadRounding.down(2.4)).isEqualTo(0.0);
        assertThat(LoadRounding.down(-3)).isEqualTo(0.0);
    }
}
