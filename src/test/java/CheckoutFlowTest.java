import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Bài 3, BẢN TỐI ƯU: dùng Page Object sơ khai, Explicit Wait nằm trong page,
 * locator theo id, không còn Thread.sleep và không giữ element cũ.
 */
public class CheckoutFlowTest extends BaseTest {

    @Test(description = "Bản tối ưu: Login -> thêm sản phẩm -> checkout bằng Page Object")
    public void should_CompleteCheckout_When_AddingOneProduct() {
        InventoryPage inventory = new LoginPage(driver, wait).open().loginAs("standard_user", "secret_sauce");
        Assert.assertTrue(inventory.isLoaded(), "Trang san pham phai hien thi sau khi login");

        inventory.addToCart("sauce-labs-backpack");
        Assert.assertEquals(inventory.cartBadgeCount(), 1, "So luong tren bieu tuong gio hang");

        CartPage cart = inventory.openCart();
        Assert.assertEquals(cart.itemNames().get(0), "Sauce Labs Backpack");

        CheckoutPage checkout = cart.checkout()
                .fillInfo("An", "Nguyen", "70000")
                .continueToOverview();
        Assert.assertEquals(checkout.overviewItemNames().get(0), "Sauce Labs Backpack");
        Assert.assertTrue(checkout.totalLabel().contains("Total"), "Dong tong tien: " + checkout.totalLabel());

        checkout.finish();
        Assert.assertTrue("Thank you for your order!".equalsIgnoreCase(checkout.completeHeader()),
                "Thong bao hoan tat: " + checkout.completeHeader());
    }
}
