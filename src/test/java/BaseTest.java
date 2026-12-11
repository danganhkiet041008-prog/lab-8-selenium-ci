import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public abstract class BaseTest {

    protected static final By USERNAME_INPUT = By.id("user-name");
    protected static final By PASSWORD_INPUT = By.id("password");
    protected static final By LOGIN_BUTTON = By.id("login-button");
    protected static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    private static final ThreadLocal<WebDriver> DRIVER_THREAD = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> WAIT_THREAD = new ThreadLocal<>();
    private static final ThreadLocal<String> BROWSER_THREAD = new ThreadLocal<>();

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String browserName;

    @Parameters({"browser", "headless"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("chrome") String browser, @Optional("false") String headless) {
        String targetBrowser = System.getProperty("browser", browser);
        String isHeadless = System.getProperty("headless", headless);

        browserName = targetBrowser;
        BROWSER_THREAD.set(targetBrowser);
        System.out.println("[SETUP] browser=" + targetBrowser + ", headless=" + isHeadless);

        driver = DriverFactory.create(targetBrowser, Boolean.parseBoolean(isHeadless));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        DRIVER_THREAD.set(driver);
        WAIT_THREAD.set(wait);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver webDriver = driver();
        if (webDriver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                System.out.println("[FAILED] " + result.getName() + " | url = " + currentUrlSafely());
                ScreenshotUtil.take(webDriver, "FAILED-" + BROWSER_THREAD.get() + "-" + result.getName());
            }
        } finally {
            webDriver.quit();
            DRIVER_THREAD.remove();
            WAIT_THREAD.remove();
            BROWSER_THREAD.remove();
        }
    }

    protected WebDriver driver() {
        return DRIVER_THREAD.get() != null ? DRIVER_THREAD.get() : driver;
    }

    protected WebDriverWait waiter() {
        return WAIT_THREAD.get() != null ? WAIT_THREAD.get() : wait;
    }

    protected void openLoginPage() {
        driver().get("https://saucedemo.com");
    }

    protected void login(String username, String password) {
        driver().findElement(USERNAME_INPUT).clear();
        driver().findElement(USERNAME_INPUT).sendKeys(username);
        driver().findElement(PASSWORD_INPUT).clear();
        driver().findElement(PASSWORD_INPUT).sendKeys(password);
        driver().findElement(LOGIN_BUTTON).click();
    }

    protected void loginAsStandardUser() {
        openLoginPage();
        login("standard_user", "secret_sauce");
    }

    private String currentUrlSafely() {
        try {
            return driver().getCurrentUrl();
        } catch (RuntimeException e) {
            return "(cannot read url: " + e.getClass().getSimpleName() + ")";
        }
    }
}