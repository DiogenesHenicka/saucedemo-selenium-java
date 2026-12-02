package io.github.diogeneshenicka.saucedemo.tests;

import io.github.diogeneshenicka.saucedemo.pages.InventoryPage;
import io.github.diogeneshenicka.saucedemo.support.DriverFactory;
import io.github.diogeneshenicka.saucedemo.support.ScreenshotOnFailure;
import io.github.diogeneshenicka.saucedemo.support.TestData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

/** Cada teste abre um navegador novo e o fecha no final: testes 100% independentes. */
@Tag("regression")
@ExtendWith(ScreenshotOnFailure.class)
abstract class BaseTest {

    protected static final TestData DATA = TestData.get();

    protected WebDriver driver;

    @BeforeEach
    void startBrowser() {
        driver = DriverFactory.start();
    }

    @AfterEach
    void closeBrowser() {
        DriverFactory.quit();
    }

    /** Abre a vitrine já logado com o usuário padrão. */
    protected InventoryPage openInventoryAsStandardUser() {
        return new InventoryPage(driver).openLoggedInAs(DATA.users().valid().username());
    }
}
