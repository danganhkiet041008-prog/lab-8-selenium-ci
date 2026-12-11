import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CheckoutFlowDraftTest extends BaseTest {

    private static final String BASE_URL = "https://saucedemo.com";
    private static final String USERNAME = "standard_user";
    private static final String PASSWORD = "secret_sauce";

    private static final String FIRST_NAME = "An";
    private static final String LAST_NAME = "Nguyen";
    private static final String POSTAL_CODE = "70000";
    private static final String EXPECTED_SUCCESS_MSG = "Thank you for your order!";

    // Locators - Login Page
    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-button");

    // Locators - Inventory & Cart
    private final By firstItemTitle = By.cssSelector(".inventory_item:first-of-type .inventory_item_name");
    private final By firstItemAddBtn = By.cssSelector(".inventory_item:first-of-type button.btn_inventory");
    private final By cartBadge = By.className("shopping_cart_badge");
    private final By cartLink = By.className("shopping_cart_link");
    private final By cartItemName = By.className("inventory_item_name");
    private final By checkoutButton = By.id("checkout");

    // Locators - Checkout Steps
    private final By firstNameInput = By.id("first-name");
    private final By lastNameInput = By.id("last-name");
    private final By postalCodeInput = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By summaryTotalLabel = By.className("summary_total_label");
    private final By finishButton = By.id("finish");
    private final By completeHeader = By.className("complete-header");

    @Test(description = "Kiểm thử toàn bộ luồng đặt hàng E2E trên SauceDemo")
    public void testCheckoutFlowEndToEnd() {
        // Bước 1: Mở trang và đăng nhập
        openLoginPageAndSignIn(USERNAME, PASSWORD);
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"),
                "Đăng nhập thất bại, không chuyển hướng tới trang sản phẩm!");

        // Bước 2: Lưu tên sản phẩm đầu tiên và thêm vào giỏ hàng
        String selectedProductName = wait.until(
                ExpectedConditions.visibilityOfElementLocated(firstItemTitle)).getText();
        wait.until(ExpectedConditions.elementToBeClickable(firstItemAddBtn)).click();

        String badgeCount = wait.until(
                ExpectedConditions.visibilityOfElementLocated(cartBadge)).getText();
        Assert.assertEquals(badgeCount, "1", "Số lượng trên icon giỏ hàng phải là 1!");

        // Bước 3: Mở giỏ hàng và đối chiếu sản phẩm
        driver.findElement(cartLink).click();
        wait.until(ExpectedConditions.urlContains("cart.html"));

        String itemInCart = wait.until(
                ExpectedConditions.visibilityOfElementLocated(cartItemName)).getText();
        Assert.assertEquals(itemInCart, selectedProductName,
                "Sản phẩm trong giỏ hàng không khớp với sản phẩm đã chọn!");

        // Bước 4: Bấm Checkout và điền thông tin giao hàng
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButton)).click();
        wait.until(ExpectedConditions.urlContains("checkout-step-one.html"));

        fillShippingInformation(FIRST_NAME, LAST_NAME, POSTAL_CODE);
        driver.findElement(continueButton).click();

        // Bước 5: Xác nhận đơn hàng ở trang Overview
        wait.until(ExpectedConditions.urlContains("checkout-step-two.html"));
        WebElement totalElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(summaryTotalLabel));
        Assert.assertTrue(totalElement.isDisplayed(), "Không hiển thị tổng tiền thanh toán!");

        wait.until(ExpectedConditions.elementToBeClickable(finishButton)).click();

        // Bước 6: Kiểm tra hoàn tất đặt hàng
        wait.until(ExpectedConditions.urlContains("checkout-complete.html"));
        String actualMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(completeHeader)).getText().trim();
        Assert.assertEquals(actualMessage, EXPECTED_SUCCESS_MSG,
                "Thông báo xác nhận đơn hàng không đúng mong đợi!");
    }

    private void openLoginPageAndSignIn(String user, String pass) {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput)).sendKeys(user);
        driver.findElement(passwordInput).sendKeys(pass);
        driver.findElement(loginButton).click();
    }

    private void fillShippingInformation(String firstName, String lastName, String zipCode) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput)).sendKeys(firstName);
        driver.findElement(lastNameInput).sendKeys(lastName);
        driver.findElement(postalCodeInput).sendKeys(zipCode);
    }
}
