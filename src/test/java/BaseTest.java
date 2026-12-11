import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Lớp cha dùng chung: mở trình duyệt trước mỗi test, đóng sau mỗi test.
 * Tên trình duyệt lấy từ parameter "browser" trong testng.xml (mặc định chrome).
 */
public abstract class BaseTest {

    protected static final By USERNAME_INPUT = By.id("user-name");
    protected static final By PASSWORD_INPUT = By.id("password");
    protected static final By LOGIN_BUTTON = By.id("login-button");
    protected static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String browserName;

    @Parameters({"browser", "headless"})
    @BeforeMethod
    public void setUp(@Optional("chrome") String browser, @Optional("false") String headless) {
        browserName = browser;
        System.out.println("[SETUP] browser=" + browser + ", headless=" + headless);
        driver = DriverFactory.create(browser, Boolean.parseBoolean(headless));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver == null) {
            return;
        }
        if (result.getStatus() == ITestResult.FAILURE) {
            System.out.println("[FAILED] " + result.getName() + " | url = " + currentUrlSafely());
            ScreenshotUtil.take(driver, "FAILED-" + browserName + "-" + result.getName());
        }
        driver.quit();
    }

    protected WebDriver driver() {
        return driver;
    }

    protected WebDriverWait waiter() {
        return wait;
    }

    protected void openLoginPage() {
        driver.get("https://saucedemo.com");
    }

    protected void login(String username, String password) {
        driver.findElement(USERNAME_INPUT).clear();
        driver.findElement(USERNAME_INPUT).sendKeys(username);
        driver.findElement(PASSWORD_INPUT).clear();
        driver.findElement(PASSWORD_INPUT).sendKeys(password);
        driver.findElement(LOGIN_BUTTON).click();
    }

    protected void loginAsStandardUser() {
        openLoginPage();
        login("standard_user", "secret_sauce");
    }

    private String currentUrlSafely() {
        try {
            return driver.getCurrentUrl();
        } catch (RuntimeException e) {
            return "(cannot read url: " + e.getClass().getSimpleName() + ")";
        }
    }
}