package io.github.diogeneshenicka.saucedemo.support;

import java.util.Locale;

/** "Sauce Labs Backpack" -> "sauce-labs-backpack" (padrão dos atributos data-test do site). */
public final class Slug {

    private Slug() {
    }

    public static String of(String productName) {
        return productName.toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
    }
}
