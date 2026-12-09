package com.lcs.bff;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;

class ReturnPathTest {

    @Test
    void onlyRelativePathsAreAccepted() {
        assertThat(ReturnPath.of("/plans/7?tab=members#top")).isEqualTo("/plans/7?tab=members#top");
        assertThat(ReturnPath.of("/")).isEqualTo("/");

        SoftAssertions softly = new SoftAssertions();
        for (String unsafe : new String[] {
            null,
            "",
            "//evil.example/path",
            "/\\evil.example",
            "\\\\evil.example",
            "https://evil.example/plans",
            "http:/evil.example",
            "javascript:alert(1)",
            "evil.example/plans",
            "plans",
            "/\t/evil.example",
            "/\n/evil.example",
            "/" + "a".repeat(2048)
        }) {
            softly.assertThat(ReturnPath.of(unsafe)).as("return=%s", unsafe).isEqualTo("/");
        }
        softly.assertAll();
    }
}
