package io.github.diogeneshenicka.saucedemo.pages;

import io.github.diogeneshenicka.saucedemo.support.Money;
import io.github.diogeneshenicka.saucedemo.support.Slug;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;

/** Page Object da listagem de produtos (inventário). */
public class InventoryPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By NAMES = dataTest("inventory-item-name");
    private static final By PRICES = dataTest("inventory-item-price");
    private static final By SORT = dataTest("product-sort-container");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");
    private static final By CART_LINK = dataTest("shopping-cart-link");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Atalho de login: grava o cookie de sessão que o site cria após o login e abre a vitrine.
     * O login pela tela continua coberto pelos testes de LoginTest.
     */
    @Step("Entrar direto na vitrine como \"{username}\" (cookie de sessão)")
    public InventoryPage openLoggedInAs(String username) {
        driver.get(BASE_URL + "/");
        driver.manage().addCookie(new Cookie("session-username", username));
        driver.get(BASE_URL + "/inventory.html");
        return shouldBeLoaded();
    }

    public InventoryPage shouldBeLoaded() {
        waitForPath("/inventory.html");
        wait.until(ExpectedConditions.textToBe(TITLE, "Products"));
        return this;
    }

    public String title() {
        return text(TITLE);
    }

    @Step("Adicionar ao carrinho: {products}")
    public InventoryPage addProducts(List<String> products) {
        products.forEach(p -> click(dataTest("add-to-cart-" + Slug.of(p))));
        return this;
    }

    public InventoryPage addProduct(String product) {
        return addProducts(List.of(product));
    }

    @Step("Remover da vitrine: {product}")
    public InventoryPage removeProduct(String product) {
        click(dataTest("remove-" + Slug.of(product)));
        return this;
    }

    public boolean isRemoveButtonVisible(String product) {
        return visible(dataTest("remove-" + Slug.of(product))).isDisplayed();
    }

    /** Número exibido no ícone do carrinho; 0 quando o contador some. */
    public int cartCount() {
        List<String> badge = texts(CART_BADGE);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.getFirst());
    }

    /** Espera o contador chegar ao valor esperado (ou sumir, quando 0). */
    public int waitCartCount(int expected) {
        if (expected == 0) {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(CART_BADGE));
        } else {
            wait.until(ExpectedConditions.textToBe(CART_BADGE, String.valueOf(expected)));
        }
        return cartCount();
    }

    @Step("Ordenar produtos por \"{option}\"")
    public InventoryPage sortBy(String option) {
        new Select(visible(SORT)).selectByValue(option);
        return this;
    }

    public List<String> productNames() {
        return texts(NAMES);
    }

    public List<BigDecimal> productPrices() {
        return texts(PRICES).stream().map(Money::parse).toList();
    }

    @Step("Abrir o carrinho")
    public CartPage goToCart() {
        click(CART_LINK);
        return new CartPage(driver).shouldBeLoaded();
    }
}
