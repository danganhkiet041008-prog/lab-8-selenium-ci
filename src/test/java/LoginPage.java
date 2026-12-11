import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của trang đăng nhập saucedemo. */
public class LoginPage extends BasePage {

    // Locator dùng id / data-test: ổn định, không phụ thuộc vị trí hay giao diện
    private static final By USERNAME = By.id("user-name");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public LoginPage open() {
        driver.get(BASE_URL);
        waitVisible(USERNAME);
        log("opened login page");
        return this;
    }

    public InventoryPage loginAs(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
        wait.until(ExpectedConditions.urlContains("/inventory.html"));
        return new InventoryPage(driver, wait);
    }

    public boolean isLoginFormVisible() {
        return waitVisible(USERNAME).isDisplayed() && waitVisible(LOGIN_BUTTON).isDisplayed();
    }
}
