package io.github.diogeneshenicka.saucedemo.tests;

import io.github.diogeneshenicka.saucedemo.pages.CheckoutPage;
import io.github.diogeneshenicka.saucedemo.pages.InventoryPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Checkout")
class CheckoutTest extends BaseTest {

    /** Adiciona os N primeiros produtos e abre a etapa de dados do cliente. */
    private CheckoutPage goToCheckoutWith(int quantity) {
        return openInventoryAsStandardUser()
                .addProducts(DATA.firstProducts(quantity))
                .goToCart()
                .checkout();
    }

    private CheckoutPage fillDefaultCustomer(CheckoutPage checkout) {
        var c = DATA.customer();
        return checkout.fillCustomer(c.firstName(), c.lastName(), c.postalCode());
    }

    @Test
    @Tag("smoke")
    @DisplayName("Fluxo completo até \"Thank you for your order!\"")
    void completePurchase() {
        CheckoutPage checkout = fillDefaultCustomer(goToCheckoutWith(2))
                .overviewShouldBeLoaded()
                .finish();

        assertThat(checkout.confirmationMessage()).isEqualTo("Thank you for your order!");
        // Após o pedido o carrinho deve ficar vazio
        assertThat(new InventoryPage(driver).waitCartCount(0)).isZero();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            Nome vazio exibe erro              | ''    | Silva | 01310-100 | Error: First Name is required
            Sobrenome vazio exibe erro         | Maria | ''    | 01310-100 | Error: Last Name is required
            CEP vazio exibe erro               | Maria | Silva | ''        | Error: Postal Code is required
            Todos os campos vazios exibem erro | ''    | ''    | ''        | Error: First Name is required
            """)
    @DisplayName("Campos obrigatórios")
    void requiredFieldsShowError(String scenario, String firstName, String lastName, String postalCode,
                                 String expectedMessage) {
        CheckoutPage checkout = goToCheckoutWith(1).fillCustomer(firstName, lastName, postalCode);

        assertThat(checkout.errorMessage()).isEqualTo(expectedMessage);
    }

    @ParameterizedTest(name = "Total = subtotal + imposto com {0} item(ns)")
    @ValueSource(ints = {1, 3, 6})
    @DisplayName("Conta do valor total")
    void totalEqualsSubtotalPlusTax(int quantity) {
        CheckoutPage checkout = fillDefaultCustomer(goToCheckoutWith(quantity)).overviewShouldBeLoaded();

        BigDecimal itemsSum = checkout.itemPrices().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(checkout.itemPrices()).hasSize(quantity);
        assertThat(checkout.subtotal()).as("subtotal = soma dos itens").isEqualByComparingTo(itemsSum);
        assertThat(checkout.total()).as("total = subtotal + imposto")
                .isEqualByComparingTo(checkout.subtotal().add(checkout.tax()));
    }
}
