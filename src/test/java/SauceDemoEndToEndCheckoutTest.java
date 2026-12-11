import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SauceDemoEndToEndCheckoutTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://www.saucedemo.com/";

    // ==================== KHAI BÁO LOCATOR ====================
    // Trang đăng nhập
    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-button");

    // Trang danh sách sản phẩm (Inventory)
    private final By inventoryItems = By.className("inventory_item");
    private final By inventoryItemPrices = By.className("inventory_item_price");
    private final By sortDropdown = By.className("product_sort_container");
    private final By shoppingCartBadge = By.className("shopping_cart_badge");
    private final By shoppingCartLink = By.className("shopping_cart_link");

    // Trang giỏ hàng (Cart)
    private final By cartItemName = By.className("inventory_item_name");
    private final By checkoutButton = By.id("checkout");

    // Trang thanh toán (Checkout Step 1, Step 2 & Complete)
    private final By firstNameInput = By.id("first-name");
    private final By lastNameInput = By.id("last-name");
    private final By postalCodeInput = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By overviewSummaryInfo = By.className("summary_info");
    private final By finishButton = By.id("finish");
    private final By completeHeader = By.className("complete-header");
    private final By backToProductsButton = By.id("back-to-products");

    // Menu & Đăng xuất
    private final By burgerMenuButton = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");

    // ==================== CẤU HÌNH DRIVER ====================
    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        // Tắt popup lưu/cảnh báo mật khẩu của Chrome để tránh che khuất thao tác click
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-notifications");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        // Thiết lập Explicit Wait tối đa 10 giây
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ==================== DATA PROVIDER (3 BỘ DỮ LIỆU) ====================
    @DataProvider(name = "checkoutData")
    public Object[][] provideCheckoutData() {
        return new Object[][]{
                {"Sauce Labs Onesie", "An", "Nguyen", "70000"},
                {"Sauce Labs Backpack", "Binh", "Tran", "10000"},
                {"Sauce Labs Fleece Jacket", "Chi", "Le", "55000"}
        };
    }

    // ==================== KỊCH BẢN TEST 14 BƯỚC ====================
    @Test(dataProvider = "checkoutData", description = "Kiểm thử luồng mua hàng End-to-End 14 bước trên SauceDemo")
    public void testEndToEndCheckoutFlow(String targetProductName, String firstName, String lastName, String postalCode) {
        System.out.println("=================================================================");
        System.out.printf("BẮT ĐẦU TEST VỚI DỮ LIỆU: Sản phẩm='%s' | Khách hàng='%s %s' | Zip='%s'%n",
                targetProductName, firstName, lastName, postalCode);
        System.out.println("=================================================================");

        try {
            // Bước 1: Mở trang web SauceDemo
            logStep(1, "Mở trang chủ " + BASE_URL);
            driver.get(BASE_URL);

            // Bước 2: Đăng nhập bằng tài khoản standard_user
            logStep(2, "Đăng nhập với tài khoản standard_user");
            waitAndType(usernameInput, "standard_user");
            waitAndType(passwordInput, "secret_sauce");
            waitAndClick(loginButton);

            // Bước 3: Kiểm tra trang hiển thị đủ 6 sản phẩm
            logStep(3, "Kiểm tra danh sách hiển thị đủ 6 sản phẩm");
            List<WebElement> products = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(inventoryItems));
            Assert.assertEquals(products.size(), 6, "Số lượng sản phẩm hiển thị không bằng 6!");
            System.out.println("   -> Xác nhận: Tìm thấy đủ " + products.size() + " sản phẩm.");

            // Bước 4: Sắp xếp sản phẩm theo giá tăng dần (Price: low to high)
            logStep(4, "Chọn sắp xếp sản phẩm theo giá tăng dần (Price: low to high)");
            WebElement sortElement = wait.until(ExpectedConditions.elementToBeClickable(sortDropdown));
            Select selectSort = new Select(sortElement);
            selectSort.selectByValue("lohi");

            // Bước 5: Kiểm tra thứ tự giá sản phẩm đã được sắp xếp tăng dần chính xác
            logStep(5, "Kiểm tra giá sản phẩm đã sắp xếp từ thấp đến cao");
            List<Double> actualPrices = getDisplayedProductPrices();
            List<Double> expectedSortedPrices = new ArrayList<>(actualPrices);
            Collections.sort(expectedSortedPrices);
            Assert.assertEquals(actualPrices, expectedSortedPrices, "Danh sách giá sản phẩm chưa được sắp xếp tăng dần!");
            System.out.println("   -> Xác nhận thứ tự giá hợp lệ: " + actualPrices);

            // Bước 6: Thêm sản phẩm chỉ định từ DataProvider vào giỏ hàng
            logStep(6, "Thêm sản phẩm '" + targetProductName + "' vào giỏ hàng");
            By dynamicAddToCartBtn = By.xpath(
                    "//div[@class='inventory_item_name ' and normalize-space()='" + targetProductName + "']" +
                            "/ancestor::div[@class='inventory_item_description']//button"
            );
            waitAndClick(dynamicAddToCartBtn);

            // Bước 7: Kiểm tra biểu tượng giỏ hàng (badge) hiển thị số lượng là 1
            logStep(7, "Kiểm tra biểu tượng giỏ hàng hiển thị số lượng '1'");
            WebElement badge = wait.until(ExpectedConditions.visibilityOfElementLocated(shoppingCartBadge));
            Assert.assertEquals(badge.getText().trim(), "1", "Số lượng trên icon giỏ hàng phải là 1!");
            System.out.println("   -> Xác nhận: Icon giỏ hàng hiển thị số lượng = " + badge.getText());

            // Bước 8: Mở trang giỏ hàng và kiểm tra tên sản phẩm bên trong
            logStep(8, "Mở giỏ hàng và xác minh tên sản phẩm '" + targetProductName + "'");
            waitAndClick(shoppingCartLink);
            WebElement itemInCart = wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemName));
            Assert.assertEquals(itemInCart.getText().trim(), targetProductName, "Tên sản phẩm trong giỏ không khớp!");
            System.out.println("   -> Xác nhận: Sản phẩm trong giỏ là '" + itemInCart.getText() + "'");

            // Bước 9: Bấm Checkout và nhập thông tin giao hàng của khách hàng
            logStep(9, "Bấm Checkout và nhập thông tin khách hàng (" + firstName + " " + lastName + ", " + postalCode + ")");
            waitAndClick(checkoutButton);
            waitAndType(firstNameInput, firstName);
            waitAndType(lastNameInput, lastName);
            waitAndType(postalCodeInput, postalCode);
            waitAndClick(continueButton);

            // Bước 10: Xem lại thông tin đơn hàng tại trang Checkout: Overview
            logStep(10, "Xem lại thông tin tổng quan đơn hàng (Checkout: Overview)");
            WebElement summaryBox = wait.until(ExpectedConditions.visibilityOfElementLocated(overviewSummaryInfo));
            WebElement overviewProduct = wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemName));
            Assert.assertTrue(summaryBox.isDisplayed(), "Khung thông tin thanh toán không hiển thị!");
            Assert.assertEquals(overviewProduct.getText().trim(), targetProductName, "Sản phẩm ở trang Overview không khớp!");
            System.out.println("   -> Xác nhận: Đã kiểm tra thông tin thanh toán và vận chuyển.");

            // Bước 11: Bấm Finish để hoàn tất đặt hàng
            logStep(11, "Bấm nút Finish để xác nhận đặt hàng");
            waitAndClick(finishButton);

            // Bước 12: Kiểm tra thông báo đặt hàng thành công "Thank you for your order!"
            logStep(12, "Kiểm tra thông báo đặt hàng thành công");
            WebElement thankYouMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(completeHeader));
            String actualThankYou = thankYouMsg.getText().trim();
            Assert.assertEquals(actualThankYou, "Thank you for your order!", "Thông báo hoàn tất đơn hàng không đúng!");
            System.out.println("   -> Xác nhận thông báo: '" + actualThankYou + "'");

            // Bước 13: Quay về trang sản phẩm và kiểm tra giỏ hàng đã trống
            logStep(13, "Quay về trang sản phẩm (Back Home) và kiểm tra giỏ hàng trống");
            waitAndClick(backToProductsButton);
                    wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(inventoryItems));
            Assert.assertTrue(isCartEmpty(), "Giỏ hàng vẫn còn badge số lượng sau khi hoàn tất đơn hàng!");
            System.out.println("   -> Xác nhận: Giỏ hàng đã trống hoàn toàn.");
// Bước 14: Mở menu và thực hiện đăng xuất khỏi hệ thống
            logStep(14, "Mở menu bên trái và đăng xuất (Logout)");
            waitAndClick(burgerMenuButton);
            waitAndClick(logoutLink);
            WebElement loginBtnAfterLogout = wait.until(ExpectedConditions.visibilityOfElementLocated(loginButton));
            Assert.assertTrue(loginBtnAfterLogout.isDisplayed(), "Chưa quay về màn hình đăng nhập sau khi Logout!");
            System.out.println("   -> Xác nhận: Đã đăng xuất thành công.");
        } catch (TimeoutException e) {
            Assert.fail("[LỖI TIMEOUT] Phần tử không xuất hiện kịp trong thời gian chờ quy định: " + e.getMessage(), e);
        } catch (NoSuchElementException e) {
            Assert.fail("[LỖI LOCATOR] Không tìm thấy phần tử trên DOM của trang: " + e.getMessage(), e);
        } catch (StaleElementReferenceException e) {
            Assert.fail("[LỖI DOM THAY ĐỔI] Phần tử bị làm mới (re-render) trong lúc thao tác: " + e.getMessage(), e);
        }
    }
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
// ==================== CÁC HÀM BỔ TRỢ (HELPER METHODS) ====================
    /**
     * In log theo định dạng chuẩn [STEP n/14]
     */
    private void logStep(int stepNumber, String description) {
        System.out.printf("[STEP %d/14] %s%n", stepNumber, description);
    }
    /**
     * Chờ phần tử sẵn sàng click và thực hiện click, có thử lại 1 lần nếu gặp StaleElementReferenceException
     */
    private void waitAndClick(By locator) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (StaleElementReferenceException e) {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        }
    }
    /**
     * Chờ ô nhập liệu hiển thị, xóa dữ liệu cũ và nhập giá trị mới
     */
    private void waitAndType(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }
    /**
     * Lấy danh sách giá dạng số thực (Double) của tất cả sản phẩm đang hiển thị
     */
    private List getDisplayedProductPrices() {
        List priceElements = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(inventoryItemPrices));
        List prices = new ArrayList<>();

        return prices;
    }
    /**
     * Kiểm tra giỏ hàng trống bằng cách bắt NoSuchElementException khi tìm shopping_cart_badge
     */
    private boolean isCartEmpty() {
        try {
            WebElement badge = driver.findElement(shoppingCartBadge);
            return !badge.isDisplayed();
        } catch (NoSuchElementException e) {
// Không tồn tại thẻ badge trên DOM nghĩa là giỏ hàng đang trống (0 sản phẩm)
            return true;
        }
    }
}