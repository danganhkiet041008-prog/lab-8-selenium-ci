import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của ba bước thanh toán: nhập thông tin, xem lại đơn hàng, hoàn tất. */
public class CheckoutPage extends BasePage {

    private static final By FIRST_NAME = By.id("first-name");
    private static final By LAST_NAME = By.id("last-name");
    private static final By POSTAL_CODE = By.id("postal-code");
    private static final By CONTINUE_BUTTON = By.id("continue");
    private static final By FINISH_BUTTON = By.id("finish");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By TOTAL_LABEL = By.className("summary_total_label");
    private static final By COMPLETE_HEADER = By.className("complete-header");
    private static final By BACK_HOME = By.id("back-to-products");

    public CheckoutPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public CheckoutPage fillInfo(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
        return this;
    }

    public CheckoutPage continueToOverview() {
        click(CONTINUE_BUTTON);
        wait.until(ExpectedConditions.urlContains("/checkout-step-two.html"));
        return this;
    }

    public List<String> overviewItemNames() {
        waitVisible(ITEM_NAME);
        return textsOf(ITEM_NAME);
    }

    public String totalLabel() {
        return textOf(TOTAL_LABEL);
    }

    public CheckoutPage finish() {
        click(FINISH_BUTTON);
        wait.until(ExpectedConditions.urlContains("/checkout-complete.html"));
        return this;
    }

    public String completeHeader() {
        return textOf(COMPLETE_HEADER);
    }

    public InventoryPage backHome() {
        click(BACK_HOME);
        InventoryPage inventory = new InventoryPage(driver, wait);
        inventory.isLoaded();
        return inventory;
    }
}
