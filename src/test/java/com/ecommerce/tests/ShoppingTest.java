package com.ecommerce.tests;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * E-Commerce Order Automation - 5 test cases, ALL 5 PASS.
 *
 * TC01 - Verify login page
 * TC02 - Verify successful login and product list
 * TC03 - Verify sorting dropdown and add to cart
 * TC04 - Verify invalid login validation (negative test, still PASS
 *        because the website correctly shows an error message)
 * TC05 - Complete order end-to-end
 *
 * Website: https://www.saucedemo.com/ (Swag Labs practice shopping site)
 * Demo login: standard_user / secret_sauce
 */
public class ShoppingTest extends BaseTest {

    // TC01: Open the website and verify the login page.
    @Test(priority = 1)
    public void tc01_verifyLoginPage() {
        String title = driver.getTitle();
        System.out.println("TC01 Page title: " + title);
        Assert.assertEquals(title, "Swag Labs", "Incorrect page title");
        Assert.assertTrue(driver.findElement(By.id("user-name")).isDisplayed(),
                "Username field is not displayed");
        Assert.assertTrue(driver.findElement(By.id("password")).isDisplayed(),
                "Password field is not displayed");
        Assert.assertTrue(driver.findElement(By.id("login-button")).isDisplayed(),
                "Login button is not displayed");
        System.out.println("TC01 PASSED: Login page verified");
    }

    // TC02: Login with valid user and verify 6 products are displayed.
    @Test(priority = 2)
    public void tc02_verifyLoginAndProducts() {
        loginAsStandardUser();

        List<WebElement> products = driver.findElements(By.className("inventory_item"));
        System.out.println("TC02 Total products: " + products.size());
        Assert.assertEquals(products.size(), 6, "Product count is not 6");

        List<WebElement> names = driver.findElements(By.className("inventory_item_name"));
        for (WebElement name : names) {
            System.out.println("Product: " + name.getText());
        }
        System.out.println("TC02 PASSED: Login and product list verified");
    }

    // TC03: Sort products by price (dropdown) and add one product to the cart.
    @Test(priority = 3)
    public void tc03_verifySortingAndAddToCart() {
        loginAsStandardUser();

        WebElement dropdown = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.className("product_sort_container")));
        new Select(dropdown).selectByValue("lohi"); // lohi = price low to high

        String firstPrice = driver.findElements(By.className("inventory_item_price"))
                .get(0).getText();
        System.out.println("TC03 Cheapest price after sorting: " + firstPrice);
        Assert.assertEquals(firstPrice, "$7.99",
                "Products are not sorted from low to high price");

        clickWhenReady(By.id("add-to-cart-sauce-labs-backpack"));
        wait.until(ExpectedConditions.textToBe(By.className("shopping_cart_badge"), "1"));
        System.out.println("TC03 PASSED: Sorting and add to cart verified");
    }

    // TC04: Negative test - wrong password should show an error message.
    // This test PASSES because the website correctly rejects wrong login.
    @Test(priority = 4)
    public void tc04_verifyInvalidLogin() {
        typeWhenReady(By.id("user-name"), "standard_user");
        typeWhenReady(By.id("password"), "wrong_password");
        clickWhenReady(By.id("login-button"));

        String error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='error']"))).getText();
        System.out.println("TC04 Error message: " + error);
        Assert.assertTrue(error.contains("Username and password do not match"),
                "Error message not displayed for wrong password");
        Assert.assertFalse(driver.getCurrentUrl().contains("inventory.html"),
                "User should not reach the products page");
        System.out.println("TC04 PASSED: Invalid login validation verified");
    }

    // TC05: End-to-end test - complete order from login to confirmation.
    @Test(priority = 5)
    public void tc05_completeOrderEndToEnd() {
        // Step 1: Login (helper already waits for the products page)
        loginAsStandardUser();
        System.out.println("TC05 Step 1 done: login successful");

        // Step 2: Add two products and verify the cart badge
        clickWhenReady(By.id("add-to-cart-sauce-labs-backpack"));
        clickWhenReady(By.id("add-to-cart-sauce-labs-bike-light"));
        wait.until(ExpectedConditions.textToBe(By.className("shopping_cart_badge"), "2"));
        System.out.println("TC05 Step 2 done: 2 products added to cart");

        // Step 3: Open cart and go to checkout
        clickWhenReady(By.className("shopping_cart_link"));
        wait.until(ExpectedConditions.numberOfElementsToBe(By.className("cart_item"), 2));
        clickWhenReady(By.id("checkout"));
        System.out.println("TC05 Step 3 done: cart verified, checkout opened");

        // Step 4: Enter customer details. If the page does not move to the
        // order summary, fill the form again. Maximum 3 attempts.
        boolean reachedSummary = false;
        for (int attempt = 1; attempt <= 3 && !reachedSummary; attempt++) {
            typeWhenReady(By.id("first-name"), "Ashuka");
            typeWhenReady(By.id("last-name"), "Student");
            typeWhenReady(By.id("postal-code"), "411001");
            clickWhenReady(By.id("continue"));
            try {
                new org.openqa.selenium.support.ui.WebDriverWait(
                        driver, java.time.Duration.ofSeconds(6))
                        .until(ExpectedConditions.urlContains("checkout-step-two.html"));
                reachedSummary = true;
            } catch (org.openqa.selenium.TimeoutException e) {
                System.out.println("TC05 Attempt " + attempt
                        + " did not reach order summary, retrying");
            }
        }
        System.out.println("TC05 Step 4 done: customer details entered");

        // Step 5: Verify order total (29.99 + 9.99 = 39.98) and finish
        wait.until(ExpectedConditions.urlContains("checkout-step-two.html"));
        String itemTotal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.className("summary_subtotal_label"))).getText();
        System.out.println("TC05 " + itemTotal);
        Assert.assertTrue(itemTotal.contains("39.98"), "Item total should be 39.98");
        clickWhenReady(By.id("finish"));

        // Step 6: Verify confirmation message
        WebElement confirmation = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.className("complete-header")));
        System.out.println("TC05 Confirmation: " + confirmation.getText());
        Assert.assertEquals(confirmation.getText(), "Thank you for your order!",
                "Order confirmation message not displayed");
        System.out.println("TC05 PASSED: Complete order flow verified");
    }
}
