package io.github.diogeneshenicka.saucedemo.support;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/** Massa de teste lida de src/test/resources/test_data.json. */
public record TestData(Users users, Customer customer, List<String> products) {

    public record User(String username, String password) { }

    public record Users(User valid) { }

    public record Customer(String firstName, String lastName, String postalCode) { }

    private static final TestData INSTANCE = load();

    public static TestData get() {
        return INSTANCE;
    }

    /** Os N primeiros produtos da lista. */
    public List<String> firstProducts(int quantity) {
        return products.subList(0, quantity);
    }

    private static TestData load() {
        try (InputStream in = TestData.class.getResourceAsStream("/test_data.json")) {
            return new ObjectMapper().readValue(in, TestData.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler test_data.json", e);
        }
    }
}
