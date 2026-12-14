package lab;

import java.util.Comparator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class CheckoutTest extends BaseTest {
    @Test(groups = "regression", priority = 7, retryAnalyzer = Retry.class)
    public void sortNamesDescending() {
        login();
        new Select(waitFor(By.className("product_sort_container"))).selectByValue("za");
        var names = driver().findElements(By.className("inventory_item_name")).stream()
                .map(WebElement::getText).toList();
        assertTrue(names.size() > 1);
        assertEquals(names, names.stream().sorted(Comparator.reverseOrder()).toList());
    }

    @Test(groups = "regression", priority = 8, retryAnalyzer = Retry.class)
    public void checkout() {
        openCartWithBackpack();
        element("checkout").click();
        element("first-name").sendKeys("Test");
        element("last-name").sendKeys("Buyer");
        element("postal-code").sendKeys("12345");
        element("continue").click();
        assertEquals(waitFor(By.className("inventory_item_name")).getText(), "Sauce Labs Backpack");
        element("finish").click();
        assertEquals(waitFor(By.className("complete-header")).getText(),
                "Thank you for your order!");
        assertTrue(driver().findElements(By.className("shopping_cart_badge")).isEmpty());
    }
}
