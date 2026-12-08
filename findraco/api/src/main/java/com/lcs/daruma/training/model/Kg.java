package com.lcs.daruma.training.model;

import java.math.BigDecimal;

/** A load as Lucas reads it: no trailing zeros, a comma for the decimals ("40", "17,5"). */
public final class Kg {

    private Kg() {}

    public static String format(double kg) {
        return BigDecimal.valueOf(kg).stripTrailingZeros().toPlainString().replace('.', ',');
    }
}
