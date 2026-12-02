package io.github.diogeneshenicka.saucedemo.tests;

import io.github.diogeneshenicka.saucedemo.pages.CartPage;
import io.github.diogeneshenicka.saucedemo.pages.InventoryPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Carrinho")
class CartTest extends BaseTest {

    @ParameterizedTest(name = "Carrinho contém exatamente {0} item(ns) adicionado(s)")
    @ValueSource(ints = {1, 3, 6})
    @Tag("smoke")
    @DisplayName("Itens no carrinho")
    void cartContainsExactlyAddedItems(int quantity) {
        List<String> chosen = DATA.firstProducts(quantity);
        CartPage cart = openInventoryAsStandardUser().addProducts(chosen).goToCart();

        assertThat(cart.title()).isEqualTo("Your Cart");
        // Mesmos itens, na mesma ordem, sem faltar nem sobrar
        assertThat(cart.itemNames(quantity)).containsExactlyElementsOf(chosen);
    }

    @Test
    @DisplayName("Remover item no carrinho")
    void removeItemInCart() {
        String first = DATA.products().get(0);
        String second = DATA.products().get(1);
        CartPage cart = openInventoryAsStandardUser().addProducts(List.of(first, second)).goToCart();

        cart.removeProduct(first);
        assertThat(cart.itemNames(1)).containsExactly(second);
        assertThat(cart.waitCartCount(1)).isEqualTo(1);

        cart.removeProduct(second);
        assertThat(cart.isEmpty()).isTrue();
        assertThat(cart.waitCartCount(0)).isZero();
    }

    @Test
    @DisplayName("\"Continue Shopping\" mantém os itens")
    void continueShoppingKeepsItems() {
        InventoryPage inventory = openInventoryAsStandardUser()
                .addProduct(DATA.products().get(2))
                .goToCart()
                .continueShopping();

        assertThat(inventory.title()).isEqualTo("Products");
        assertThat(inventory.waitCartCount(1)).isEqualTo(1);
    }
}
