package io.github.diogeneshenicka.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Base dos Page Objects: concentra as esperas explícitas.
 * O Selenium não espera sozinho, então toda interação passa por um WebDriverWait (nunca Thread.sleep).
 */
public abstract class BasePage {

    public static final String BASE_URL = "https://www.saucedemo.com";

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /** Seletor pelo atributo data-test, o mais estável do site. */
    protected static By dataTest(String value) {
        return By.cssSelector("[data-test=\"" + value + "\"]");
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    protected List<String> texts(By locator) {
        return driver.findElements(locator).stream().map(e -> e.getText().trim()).toList();
    }

    protected void waitForPath(String path) {
        wait.until(ExpectedConditions.urlToBe(BASE_URL + path));
    }

    public String currentPath() {
        return driver.getCurrentUrl().replace(BASE_URL, "");
    }
}
