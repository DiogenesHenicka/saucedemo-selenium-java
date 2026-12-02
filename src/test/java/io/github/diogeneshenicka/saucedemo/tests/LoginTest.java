package io.github.diogeneshenicka.saucedemo.tests;

import io.github.diogeneshenicka.saucedemo.pages.InventoryPage;
import io.github.diogeneshenicka.saucedemo.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Login")
class LoginTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("Login válido redireciona para produtos")
    void validLoginOpensInventory() {
        var user = DATA.users().valid();
        new LoginPage(driver).open().loginAs(user.username(), user.password());

        InventoryPage inventory = new InventoryPage(driver).shouldBeLoaded();
        assertThat(inventory.title()).isEqualTo("Products");
    }

    // Cenários negativos data-driven: cada linha vira um teste independente.
    // Célula vazia ('') = campo em branco.
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            Usuário bloqueado exibe erro    | locked_out_user | secret_sauce | Epic sadface: Sorry, this user has been locked out.
            Senha inválida exibe erro       | standard_user   | senha_errada | Epic sadface: Username and password do not match any user in this service
            Usuário inexistente exibe erro  | usuario_fake    | secret_sauce | Epic sadface: Username and password do not match any user in this service
            Campos vazios exibem erro       | ''              | ''           | Epic sadface: Username is required
            Senha vazia exibe erro          | standard_user   | ''           | Epic sadface: Password is required
            """)
    @DisplayName("Login inválido")
    void invalidLoginShowsError(String scenario, String username, String password, String expectedMessage) {
        LoginPage login = new LoginPage(driver).open();
        login.loginAs(username, password);

        assertThat(login.errorMessage()).isEqualTo(expectedMessage);
        assertThat(login.currentPath()).isEqualTo("/");
    }
}
