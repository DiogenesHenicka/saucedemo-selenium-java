package io.github.diogeneshenicka.saucedemo.pages;

import io.github.diogeneshenicka.saucedemo.support.Money;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;
import java.util.List;

/** Page Object do checkout: dados do cliente, resumo do pedido e confirmação. */
public class CheckoutPage extends BasePage {

    private static final By FIRST_NAME = dataTest("firstName");
    private static final By LAST_NAME = dataTest("lastName");
    private static final By POSTAL_CODE = dataTest("postalCode");
    private static final By CONTINUE = dataTest("continue");
    private static final By ERROR = dataTest("error");
    private static final By PRICES = dataTest("inventory-item-price");
    private static final By SUBTOTAL = dataTest("subtotal-label");
    private static final By TAX = dataTest("tax-label");
    private static final By TOTAL = dataTest("total-label");
    private static final By FINISH = dataTest("finish");
    private static final By COMPLETE_HEADER = dataTest("complete-header");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    /** Campos vazios ("") são simplesmente deixados em branco. */
    @Step("Preencher dados do cliente: \"{firstName}\" \"{lastName}\" \"{postalCode}\"")
    public CheckoutPage fillCustomer(String firstName, String lastName, String postalCode) {
        waitForPath("/checkout-step-one.html");
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
        click(CONTINUE);
        return this;
    }

    public String errorMessage() {
        return text(ERROR);
    }

    public CheckoutPage overviewShouldBeLoaded() {
        waitForPath("/checkout-step-two.html");
        visible(TOTAL);
        return this;
    }

    public List<BigDecimal> itemPrices() {
        return texts(PRICES).stream().map(Money::parse).toList();
    }

    public BigDecimal subtotal() {
        return Money.parse(text(SUBTOTAL));
    }

    public BigDecimal tax() {
        return Money.parse(text(TAX));
    }

    public BigDecimal total() {
        return Money.parse(text(TOTAL));
    }

    @Step("Finalizar o pedido")
    public CheckoutPage finish() {
        click(FINISH);
        waitForPath("/checkout-complete.html");
        return this;
    }

    public String confirmationMessage() {
        return text(COMPLETE_HEADER);
    }
}
