import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của trang danh sách sản phẩm. */
public class InventoryPage extends BasePage {

    private static final By ITEM = By.className("inventory_item");
    private static final By PRICE = By.className("inventory_item_price");
    private static final By SORT = By.cssSelector("[data-test='product-sort-container']");
    private static final By CART_LINK = By.className("shopping_cart_link");
    private static final By CART_BADGE = By.className("shopping_cart_badge");
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");

    public InventoryPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public boolean isLoaded() {
        wait.until(ExpectedConditions.urlContains("/inventory.html"));
        return waitVisible(ITEM).isDisplayed();
    }

    public int productCount() {
        waitVisible(ITEM);
        return driver.findElements(ITEM).size();
    }

    /** value: az, za, lohi, hilo. */
    public InventoryPage sortBy(String value) {
        new Select(waitVisible(SORT)).selectByValue(value);
        log("sorted by " + value);
        return this;
    }

    public List<Double> prices() {
        List<Double> prices = new ArrayList<>();
        for (WebElement price : driver.findElements(PRICE)) {
            prices.add(Double.parseDouble(price.getText().replace("$", "")));
        }
        return prices;
    }

    /** Thêm sản phẩm theo mã (slug), chờ nút đổi thành "Remove" mới coi là xong. */
    public InventoryPage addToCart(String productSlug) {
        click(By.id("add-to-cart-" + productSlug));
        waitVisible(By.id("remove-" + productSlug));
        log("added to cart: " + productSlug);
        return this;
    }

    public int cartBadgeCount() {
        List<WebElement> badges = driver.findElements(CART_BADGE);
        return badges.isEmpty() ? 0 : Integer.parseInt(badges.get(0).getText());
    }

    public boolean isCartBadgePresent() {
        return isPresent(CART_BADGE);
    }

    public CartPage openCart() {
        click(CART_LINK);
        wait.until(ExpectedConditions.urlContains("/cart.html"));
        return new CartPage(driver, wait);
    }

    public LoginPage logout() {
        click(MENU_BUTTON);
        click(LOGOUT_LINK);   // click() chờ menu trượt ra xong (clickable) mới bấm
        wait.until(ExpectedConditions.urlToBe(BASE_URL + "/"));
        return new LoginPage(driver, wait);
    }
}
