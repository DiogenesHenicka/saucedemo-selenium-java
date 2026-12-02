package io.github.diogeneshenicka.saucedemo.tests;

import io.github.diogeneshenicka.saucedemo.pages.InventoryPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Comparator;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Inventário (listagem de produtos)")
class InventoryTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("Adicionar produto atualiza o contador e mostra \"Remove\"")
    void addProductUpdatesCounter() {
        String product = DATA.products().getFirst();
        InventoryPage inventory = openInventoryAsStandardUser().addProduct(product);

        assertThat(inventory.waitCartCount(1)).isEqualTo(1);
        assertThat(inventory.isRemoveButtonVisible(product)).isTrue();
    }

    @ParameterizedTest(name = "Contador com {0} produto(s)")
    @ValueSource(ints = {1, 3, 6})
    @DisplayName("Contador do carrinho")
    void counterMatchesQuantity(int quantity) {
        InventoryPage inventory = openInventoryAsStandardUser().addProducts(DATA.firstProducts(quantity));

        assertThat(inventory.waitCartCount(quantity)).isEqualTo(quantity);
    }

    @Test
    @DisplayName("Remover produtos decrementa o contador até sumir")
    void removeProductsDecrementsCounter() {
        InventoryPage inventory = openInventoryAsStandardUser().addProducts(DATA.firstProducts(2));

        inventory.removeProduct(DATA.products().get(0));
        assertThat(inventory.waitCartCount(1)).isEqualTo(1);

        inventory.removeProduct(DATA.products().get(1));
        assertThat(inventory.waitCartCount(0)).isZero();
    }

    @ParameterizedTest(name = "Ordenação por nome {1}")
    @CsvSource({"az, A-Z, false", "za, Z-A, true"})
    @DisplayName("Ordenação por nome")
    void sortByName(String option, String label, boolean descending) {
        var names = openInventoryAsStandardUser().sortBy(option).productNames();

        Comparator<String> order = descending ? Comparator.reverseOrder() : Comparator.naturalOrder();
        assertThat(names).hasSize(6).isSortedAccordingTo(order);
    }

    @ParameterizedTest(name = "Ordenação por preço {1}")
    @CsvSource({"lohi, crescente, false", "hilo, decrescente, true"})
    @DisplayName("Ordenação por preço")
    void sortByPrice(String option, String label, boolean descending) {
        var prices = openInventoryAsStandardUser().sortBy(option).productPrices();

        Comparator<java.math.BigDecimal> order = descending ? Comparator.reverseOrder() : Comparator.naturalOrder();
        assertThat(prices).hasSize(6).isSortedAccordingTo(order);
    }
}
