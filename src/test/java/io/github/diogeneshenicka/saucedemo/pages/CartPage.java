package io.github.diogeneshenicka.saucedemo.pages;

import io.github.diogeneshenicka.saucedemo.support.Slug;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Page Object do carrinho de compras. */
public class CartPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By ITEMS = dataTest("inventory-item");
    private static final By NAMES = dataTest("inventory-item-name");
    private static final By CHECKOUT = dataTest("checkout");
    private static final By CONTINUE_SHOPPING = dataTest("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage shouldBeLoaded() {
        waitForPath("/cart.html");
        wait.until(ExpectedConditions.textToBe(TITLE, "Your Cart"));
        return this;
    }

    public String title() {
        return text(TITLE);
    }

    /** Nomes dos itens, na ordem em que aparecem; espera a lista ter o tamanho esperado. */
    public List<String> itemNames(int expectedCount) {
        wait.until(ExpectedConditions.numberOfElementsToBe(NAMES, expectedCount));
        return texts(NAMES);
    }

    @Step("Remover do carrinho: {product}")
    public CartPage removeProduct(String product) {
        click(dataTest("remove-" + Slug.of(product)));
        return this;
    }

    public boolean isEmpty() {
        return wait.until(ExpectedConditions.numberOfElementsToBe(ITEMS, 0)).isEmpty();
    }

    @Step("Iniciar o checkout")
    public CheckoutPage checkout() {
        click(CHECKOUT);
        return new CheckoutPage(driver);
    }

    @Step("Clicar em \"Continue Shopping\"")
    public InventoryPage continueShopping() {
        click(CONTINUE_SHOPPING);
        return new InventoryPage(driver).shouldBeLoaded();
    }

    /** O contador do carrinho fica no cabeçalho, igual ao da vitrine. */
    public int waitCartCount(int expected) {
        return new InventoryPage(driver).waitCartCount(expected);
    }
}
