package lab;

import io.github.bonigarcia.wdm.WebDriverManager;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.*;

public abstract class BaseTest {
    private static final Properties CONFIG = new Properties();
    private static final Path SHOTS = Path.of("target", "screenshots");
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    @BeforeSuite(alwaysRun = true)
    public void configure() throws IOException {
        try (var stream = BaseTest.class.getResourceAsStream("/config.properties")) {
            CONFIG.load(stream);
        }
        Files.createDirectories(SHOTS);
        if (System.getProperty("webdriver.chrome.driver") == null) {
            WebDriverManager.chromedriver().setup();
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void start() {
        var options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000", "--incognito", "--disable-dev-shm-usage");
        if (!Boolean.getBoolean("headed")) options.addArguments("--headless=new");
        options.setExperimentalOption("prefs", Map.of("credentials_enable_service", false,
                "profile.password_manager_enabled", false));
        var browser = new ChromeDriver(options);
        DRIVER.set(browser);
        System.out.printf("%s START thread=%d session=%s%n", Instant.now(),
                Thread.currentThread().getId(), browser.getSessionId());
        browser.get(CONFIG.getProperty("url"));
    }

    @AfterMethod(alwaysRun = true)
    public void finish(ITestResult result) {
        if (driver() == null) return;
        try {
            if (result.getThrowable() != null || result.getStatus() == ITestResult.FAILURE) {
                byte[] png = ((TakesScreenshot) driver()).getScreenshotAs(OutputType.BYTES);
                String name = result.getName() + "-" + UUID.randomUUID() + ".png";
                Files.write(SHOTS.resolve(name), png);
                Allure.addAttachment(name, "image/png", new ByteArrayInputStream(png), ".png");
            }
        } catch (IOException | WebDriverException e) {
            System.err.println("Screenshot failed: " + e);
        } finally {
            try {
                System.out.printf("%s STOP session=%s%n", Instant.now(), ((ChromeDriver) driver()).getSessionId());
                driver().quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

    protected WebDriver driver() {
        return DRIVER.get();
    }

    protected WebElement visible(String id, int seconds) {
        return new WebDriverWait(driver(), Duration.ofSeconds(seconds))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
    }

    protected WebElement waitFor(By locator) {
        return new WebDriverWait(driver(), Duration.ofSeconds(Integer.parseInt(CONFIG.getProperty("timeout"))))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement element(String id) {
        return waitFor(By.id(id));
    }

    protected void submit(String username) {
        element("user-name").sendKeys(username);
        element("password").sendKeys("secret_sauce");
        element("login-button").click();
    }

    protected void login() {
        submit("standard_user");
        element("inventory_container");
    }

    protected void openCartWithBackpack() {
        login();
        element("add-to-cart-sauce-labs-backpack").click();
        element("shopping_cart_container").click();
        element("remove-sauce-labs-backpack");
    }
}
