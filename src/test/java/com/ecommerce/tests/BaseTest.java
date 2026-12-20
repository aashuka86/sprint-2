package com.ecommerce.tests;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * BaseTest contains the code that every test needs:
 * opening the browser, logging in, and closing the browser.
 * Every test class extends (inherits from) this class,
 * so we do not have to repeat this code again and again.
 */
public class BaseTest {

    WebDriver driver;
    WebDriverWait wait;

    // This runs BEFORE every single test method.
    @BeforeMethod
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        // Stop Chrome popups (notifications / password warnings) from
        // covering the page and blocking Selenium clicks.
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-save-password-bubble");
        options.addArguments("--disable-features=PasswordLeakDetection");
        options.addArguments("--no-first-run");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        // Implicit wait: if an element is not found immediately,
        // Selenium keeps trying for up to 10 seconds.
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

        // Explicit wait helper, used to wait for specific elements.
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        driver.get("https://www.saucedemo.com/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button")));
        System.out.println("Shopping website opened");
    }

    // This runs AFTER every single test method, pass or fail.
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("Browser closed");
        }
    }

    // Helper: wait until an element can be clicked, scroll to it, then click.
    public void clickWhenReady(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", element);
        element.click();
    }

    // Helper: wait until a field is visible, clear it, then type into it.
    public void typeWhenReady(By locator, String text) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        field.clear();
        field.sendKeys(text);
    }

    // Helper method: log in with the demo user given on the website.
    public void loginAsStandardUser() {
        typeWhenReady(By.id("user-name"), "standard_user");
        typeWhenReady(By.id("password"), "secret_sauce");
        clickWhenReady(By.id("login-button"));
        wait.until(ExpectedConditions.urlContains("inventory.html"));
        System.out.println("Logged in as standard_user");
    }

    // Helper method: add one product and open the cart page.
    public void addBackpackAndOpenCart() {
        clickWhenReady(By.id("add-to-cart-sauce-labs-backpack"));
        clickWhenReady(By.className("shopping_cart_link"));
        System.out.println("Backpack added and cart opened");
    }

    // Helper method: reach the checkout details form.
    public void goToCheckoutForm() {
        addBackpackAndOpenCart();
        clickWhenReady(By.id("checkout"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first-name")));
        System.out.println("Checkout form opened");
    }
}
