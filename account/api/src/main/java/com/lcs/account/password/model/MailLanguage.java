package com.lcs.account.password.model;

import java.util.Locale;

/** The languages the account writes e-mail in; any other tag reads as English. */
public enum MailLanguage {
    EN,
    PT_BR;

    /** The language of a BCP 47 tag ({@code pt-BR}, {@code pt}); null or any other tag is English. */
    public static MailLanguage fromTag(String tag) {
        if (tag == null) {
            return EN;
        }
        return tag.strip().toLowerCase(Locale.ROOT).startsWith("pt") ? PT_BR : EN;
    }
}
