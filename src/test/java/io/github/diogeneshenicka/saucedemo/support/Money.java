package io.github.diogeneshenicka.saucedemo.support;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Converte textos como "$29.99" ou "Item total: $29.99" em BigDecimal (sem erro de ponto flutuante). */
public final class Money {

    private static final Pattern VALUE = Pattern.compile("\\$(\\d+(?:\\.\\d+)?)");

    private Money() {
    }

    public static BigDecimal parse(String text) {
        Matcher m = VALUE.matcher(text);
        if (!m.find()) {
            throw new IllegalArgumentException("Valor monetário não encontrado em: " + text);
        }
        return new BigDecimal(m.group(1));
    }
}
