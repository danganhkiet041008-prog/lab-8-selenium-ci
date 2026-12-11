import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Bài 3: các test giỏ hàng, gán group cart / smoke / regression. */
public class CartTest extends BaseTest {

    private static final By ADD_BACKPACK = By.id("add-to-cart-sauce-labs-backpack");
    private static final By REMOVE_BACKPACK = By.id("remove-sauce-labs-backpack");
    private static final By CART_BADGE = By.className("shopping_cart_badge");

    @Test(groups = {"smoke", "cart"}, description = "Thêm một sản phẩm vào giỏ hàng")
    public void should_ShowBadgeOne_When_AddingOneProduct() {
        loginAsStandardUser();
        driver().findElement(ADD_BACKPACK).click();

        String badge = waiter().until(ExpectedConditions.visibilityOfElementLocated(CART_BADGE)).getText();
        Assert.assertEquals(badge, "1", "So luong tren bieu tuong gio hang");
    }

    @Test(groups = {"regression", "cart"}, description = "Xóa sản phẩm khỏi giỏ hàng")
    public void should_HideBadge_When_RemovingProduct() {
        loginAsStandardUser();
        driver().findElement(ADD_BACKPACK).click();
        waiter().until(ExpectedConditions.visibilityOfElementLocated(CART_BADGE));

        driver().findElement(REMOVE_BACKPACK).click();
        waiter().until(ExpectedConditions.invisibilityOfElementLocated(CART_BADGE));
        Assert.assertTrue(driver().findElements(CART_BADGE).isEmpty(), "Gio hang phai trong");
    }
}
