package io.github.diogeneshenicka.saucedemo.support;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;

/**
 * Extensão JUnit 5: se o teste falhar, tira um print da tela e anexa ao relatório Allure.
 * Roda logo após o teste e antes do @AfterEach, enquanto o navegador ainda está aberto.
 */
public class ScreenshotOnFailure implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext context) {
        WebDriver driver = DriverFactory.get();
        if (context.getExecutionException().isPresent() && driver != null) {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Tela no momento da falha", "image/png", new ByteArrayInputStream(png), "png");
        }
    }
}
