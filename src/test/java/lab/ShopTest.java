package lab;

import java.util.concurrent.atomic.AtomicInteger;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class ShopTest extends BaseTest {
    private final AtomicInteger attempts = new AtomicInteger();

    @Test(groups = {"smoke", "regression"}, priority = 1, retryAnalyzer = Retry.class)
    public void signIn() {
        login();
        String mode = System.getProperty("demo", "off");
        boolean inject = mode.equals("fail") || (mode.equals("retry") && attempts.getAndIncrement() == 0);
        assertEquals(driver().findElement(By.className("title")).getText(),
                inject ? "Broken title" : "Products");
    }

    @Test(groups = {"smoke", "regression"}, priority = 2, retryAnalyzer = Retry.class)
    public void addBackpack() {
        openCartWithBackpack();
        assertEquals(driver().findElement(By.className("inventory_item_name")).getText(), "Sauce Labs Backpack");
        assertEquals(driver().findElement(By.className("shopping_cart_badge")).getText(), "1");
    }

    @Test(groups = "regression", priority = 3, retryAnalyzer = Retry.class)
    public void removeBackpack() {
        openCartWithBackpack();
        element("remove-sauce-labs-backpack").click();
        assertTrue(driver().findElements(By.cssSelector(".cart_item, .shopping_cart_badge")).isEmpty());
    }

    @Test(groups = "regression", priority = 4, retryAnalyzer = Retry.class)
    public void sortByPrice() {
        login();
        new Select(driver().findElement(By.className("product_sort_container"))).selectByValue("lohi");
        var prices = driver().findElements(By.className("inventory_item_price")).stream()
                .map(item -> Double.parseDouble(item.getText().substring(1))).toList();
        assertTrue(prices.size() > 1);
        assertEquals(prices, prices.stream().sorted().toList());
    }

    @Test(groups = "regression", priority = 5, retryAnalyzer = Retry.class)
    public void logout() {
        login();
        element("react-burger-menu-btn").click();
        element("logout_sidebar_link").click();
        assertTrue(element("login-button").isDisplayed());
    }

    @Test(groups = "regression", priority = 6, dataProvider = "accounts",
            dataProviderClass = Users.class, retryAnalyzer = Retry.class)
    public void accountLogin(String user, int timeout, String expected) {
        submit(user);
        if ("locked".equals(expected)) {
            assertEquals(driver().findElement(By.cssSelector("[data-test='error']")).getText(),
                    "Epic sadface: Sorry, this user has been locked out.");
            return;
        }
        assertTrue(visible("inventory_container", timeout).isDisplayed());
        assertTrue(driver().getCurrentUrl().endsWith("/inventory.html"));
        if ("images".equals(expected)) {
            var images = driver().findElements(By.cssSelector(".inventory_item_img img"));
            assertTrue(images.size() > 1);
            assertEquals(images.stream().map(img -> img.getDomProperty("src")).distinct().count(), 1L,
                    "problem_user should see the same image for different products");
        }
    }
}
