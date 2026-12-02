# Automação de Testes E2E — SauceDemo com Selenium + Java

![CI](https://github.com/DiogenesHenicka/saucedemo-selenium-java/actions/workflows/tests.yml/badge.svg)

Projeto de portfólio de **QA / automação de testes de UI** contra o site de demonstração
[saucedemo.com](https://www.saucedemo.com), usando **Selenium WebDriver 4 + Java 21 + JUnit 5**.

Os mesmos cenários também estão automatizados em:
- [saucedemo-playwright-pytest](https://github.com/DiogenesHenicka/saucedemo-playwright-pytest) — Playwright + pytest
- [saucedemo-robot-framework](https://github.com/DiogenesHenicka/saucedemo-robot-framework) — Robot Framework + SeleniumLibrary
- [saucedemo-cypress](https://github.com/DiogenesHenicka/saucedemo-cypress) — Cypress + JavaScript

## 🎯 Objetivo

- **Page Object** com uma classe por tela e uma `BasePage` que concentra as esperas
- **Seletores estáveis**: somente atributos `data-test` do site
- **Sem `Thread.sleep`**: apenas esperas explícitas (`WebDriverWait` + `ExpectedConditions`)
- **Data-driven** com `@ParameterizedTest` (`@CsvSource` e `@ValueSource`): cada linha vira um teste
- **Massa de teste em JSON** lida com Jackson para `record`s Java
- **Testes independentes**: cada teste abre um navegador novo
- **Atalho de login por cookie** nos testes que não são de login (mais rápido e estável)
- **Asserções fluentes** com AssertJ; valores monetários com `BigDecimal` (sem erro de arredondamento)
- **Tags** `smoke` e `regression` do JUnit 5
- **Relatório Allure** com passos (`@Step`) e print automático da tela em caso de falha
- **CI** com GitHub Actions publicando o relatório como artefato
- **Maven Wrapper**: não precisa instalar o Maven

## 🧰 Tecnologias

| Ferramenta | Uso |
|---|---|
| Java 21 | Linguagem (records, text blocks, `List.getFirst()`) |
| Selenium WebDriver 4 | Automação do navegador (Chrome); o Selenium Manager baixa o driver |
| JUnit 5 (Jupiter) | Runner, testes parametrizados, tags e extensões |
| AssertJ | Asserções legíveis |
| Jackson | Leitura da massa de teste em JSON |
| Allure | Relatório HTML com passos e prints |
| Maven (wrapper) | Build e dependências |
| GitHub Actions | Integração contínua |

## 🚀 Como instalar e rodar localmente

Pré-requisitos: **JDK 21** e **Google Chrome**.

```bash
# Rodar todos os testes (headless). Na primeira vez o wrapper baixa o Maven e as dependências.
./mvnw test            # Linux/macOS
mvnw.cmd test          # Windows
```

Relatório Allure:

```bash
./mvnw allure:serve    # gera e abre o relatório no navegador
./mvnw allure:report   # só gera, em target/site/allure-maven-plugin/
```

Opções úteis:

```bash
./mvnw test -Dheadless=false                 # ver o navegador executando
./mvnw test -Dtest=LoginTest                 # apenas uma classe
./mvnw test -Dtest="CheckoutTest#completePurchase"   # apenas um método
```

## 🏷️ Rodando por tag

```bash
./mvnw test -Dgroups=smoke
./mvnw test -Dgroups=regression
./mvnw test -Dgroups="regression & !smoke"
```

No GitHub Actions também dá para disparar manualmente (**Run workflow**) informando a tag.

## 📁 Estrutura do projeto

```
├── .github/workflows/tests.yml        # pipeline de CI
├── .mvn/wrapper/ + mvnw, mvnw.cmd     # Maven Wrapper
├── pom.xml
└── src/test/
    ├── resources/
    │   ├── test_data.json             # usuário válido, cliente e lista de produtos
    │   └── allure.properties
    └── java/io/github/diogeneshenicka/saucedemo/
        ├── pages/                     # Page Objects
        │   ├── BasePage.java          # esperas explícitas e helpers
        │   ├── LoginPage.java
        │   ├── InventoryPage.java
        │   ├── CartPage.java
        │   └── CheckoutPage.java
        ├── support/
        │   ├── DriverFactory.java     # cria/fecha o Chrome (headless por padrão)
        │   ├── ScreenshotOnFailure.java  # extensão JUnit: print na falha -> Allure
        │   ├── TestData.java          # massa de teste (records)
        │   ├── Money.java             # "$29.99" -> BigDecimal
        │   └── Slug.java              # nome do produto -> data-test
        └── tests/
            ├── BaseTest.java          # abre/fecha navegador por teste
            ├── LoginTest.java
            ├── InventoryTest.java
            ├── CartTest.java
            └── CheckoutTest.java
```

## ✅ Cenários cobertos

**Login** (`LoginTest`)
- Login válido redireciona para produtos `smoke`
- Mensagens de erro: usuário bloqueado, senha inválida, usuário inexistente, campos vazios, senha vazia

**Inventário** (`InventoryTest`)
- Adicionar produto atualiza o contador e mostra "Remove" `smoke`
- Contador com 1, 3 e 6 produtos
- Remover produtos decrementa o contador até sumir
- Ordenação por nome (A-Z / Z-A) e por preço (crescente / decrescente)

**Carrinho** (`CartTest`)
- Carrinho contém exatamente os itens adicionados (1, 3 e todos) `smoke`
- Remoção de item no carrinho
- "Continue Shopping" mantém os itens

**Checkout** (`CheckoutTest`)
- Fluxo completo até "Thank you for your order!" `smoke`
- Campos obrigatórios vazios: nome, sobrenome, CEP e todos
- Subtotal = soma dos itens **e** Total = Subtotal + Imposto (1, 3 e todos os itens)

**Total: 28 testes** — 6 com a tag `smoke`.

## 🔍 Comparando as 4 versões do portfólio

| | Selenium + Java | Robot + Selenium | Playwright | Cypress |
|---|---|---|---|---|
| Linguagem | Java | Keywords (Python por baixo) | Python | JavaScript |
| Espera | `WebDriverWait` explícito | `Wait Until ...` explícito | Automática nas ações | Automática nas asserções |
| Data-driven | `@ParameterizedTest` | `[Template]` | `pytest.mark.parametrize` | `forEach` gerando `it()` |
| Relatório | Allure | `log.html` / `report.html` | pytest-html | mochawesome |

No Selenium nada é esperado automaticamente: depois de uma troca de página o elemento pode ainda
não existir. Por isso toda interação passa pela `BasePage`, que espera o elemento ficar visível
ou clicável antes de agir.
