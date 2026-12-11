import org.openqa.selenium.TimeoutException;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CheckoutDataDrivenTest extends BaseTest {

    private static final int TOTAL_STEPS = 14;

    @DataProvider(name = "checkoutData")
    public Object[][] checkoutData() {
        List<Object[]> data = new ArrayList<>(Arrays.asList(new Object[][]{
                {"A backpack", "sauce-labs-backpack", "Sauce Labs Backpack", "An", "Nguyen", "70000"},
                {"B bike_light", "sauce-labs-bike-light", "Sauce Labs Bike Light", "Binh", "Tran", "10000"},
                {"C bolt_t_shirt", "sauce-labs-bolt-t-shirt", "Sauce Labs Bolt T-Shirt", "Chi", "Le", "55000"},
        }));

        // Khi chạy workflow với intentional_fail = true (-DintentionalFail=true), thêm bộ dữ liệu cố tình sai
        if (Boolean.getBoolean("intentionalFail")) {
            data.add(new Object[]{
                    "D INTENTIONAL_FAIL",
                    "sauce-labs-backpack",
                    "Ten San Pham Co Tinh Sai",
                    "Test",
                    "Fail",
                    "99999"
            });
        }

        return data.toArray(new Object[0][]);
    }

    @Test(dataProvider = "checkoutData", description = "Checkout 14 bước với nhiều bộ dữ liệu")
    public void should_CompleteCheckout_When_UsingDataSet(String label, String productSlug, String productName,
                                                          String firstName, String lastName, String postalCode) {
        System.out.println("===== START data set: " + label + " | product = " + productName
                + " | customer = " + firstName + " " + lastName + " " + postalCode + " =====");
        try {
            runCheckoutFlow(productSlug, productName, firstName, lastName, postalCode);
            System.out.println("===== PASSED data set: " + label + " =====");
        } catch (TimeoutException e) {
            // Xử lý Timeout: log thân thiện, chụp ảnh, rồi để test fail (không che giấu lỗi)
            ExceptionLogger.log(e, "chay luong checkout cua bo du lieu '" + label + "'");
            ScreenshotUtil.take(driver, ("TIMEOUT-" + label).replaceAll("[^A-Za-z0-9_-]", "_"));
            throw e;
        }
    }

    private void runCheckoutFlow(String productSlug, String productName,
                                 String firstName, String lastName, String postalCode) {
        step(1, "Mo trang dang nhap");
        LoginPage loginPage = new LoginPage(driver, wait).open();

        step(2, "Dang nhap bang standard_user");
        InventoryPage inventory = loginPage.loginAs("standard_user", "secret_sauce");

        step(3, "Kiem tra danh sach co 6 san pham");
        Assert.assertTrue(inventory.isLoaded());
        Assert.assertEquals(inventory.productCount(), 6, "So san pham tren trang");

        step(4, "Sap xep gia tang dan va kiem tra thu tu");
        List<Double> prices = inventory.sortBy("lohi").prices();
        for (int i = 1; i < prices.size(); i++) {
            Assert.assertTrue(prices.get(i - 1) <= prices.get(i), "Gia chua tang dan: " + prices);
        }

        step(5, "Them san pham vao gio: " + productSlug);
        inventory.addToCart(productSlug);

        step(6, "Kiem tra bieu tuong gio hang = 1");
        Assert.assertEquals(inventory.cartBadgeCount(), 1);

        step(7, "Mo gio hang");
        CartPage cart = inventory.openCart();

        step(8, "Kiem tra ten san pham trong gio");
        Assert.assertEquals(cart.itemNames().get(0), productName);

        step(9, "Bam Checkout");
        CheckoutPage checkout = cart.checkout();

        step(10, "Nhap thong tin khach hang");
        checkout.fillInfo(firstName, lastName, postalCode);

        step(11, "Bam Continue va kiem tra man hinh xem lai don hang");
        checkout.continueToOverview();
        Assert.assertEquals(checkout.overviewItemNames().get(0), productName);

        step(12, "Bam Finish va kiem tra thong bao cam on");
        checkout.finish();
        Assert.assertTrue("Thank you for your order!".equalsIgnoreCase(checkout.completeHeader()),
                "Thong bao hoan tat: " + checkout.completeHeader());

        step(13, "Ve trang san pham, gio hang phai trong");
        InventoryPage backInventory = checkout.backHome();
        Assert.assertFalse(backInventory.isCartBadgePresent(), "Gio hang phai trong sau khi thanh toan");

        step(14, "Dang xuat va kiem tra quay ve trang dang nhap");
        Assert.assertTrue(backInventory.logout().isLoginFormVisible());
    }

    private void step(int number, String description) {
        System.out.println("[STEP " + number + "/" + TOTAL_STEPS + "] " + description);
    }
}
