import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của trang giỏ hàng. */
public class CartPage extends BasePage {

    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By CHECKOUT_BUTTON = By.id("checkout");

    public CartPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public List<String> itemNames() {
        waitVisible(ITEM_NAME);
        return textsOf(ITEM_NAME);
    }

    public CheckoutPage checkout() {
        click(CHECKOUT_BUTTON);
        wait.until(ExpectedConditions.urlContains("/checkout-step-one.html"));
        return new CheckoutPage(driver, wait);
    }
}
