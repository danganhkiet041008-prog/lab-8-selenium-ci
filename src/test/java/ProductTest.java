import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Bài 3: các test trang sản phẩm, gán group product / smoke / regression. */
public class ProductTest extends BaseTest {

    private static final By ITEM = By.className("inventory_item");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By SORT_DROPDOWN = By.cssSelector("[data-test='product-sort-container']");

    @Test(groups = {"smoke", "product"}, description = "Trang sản phẩm hiển thị đủ 6 sản phẩm")
    public void should_ShowSixProducts_When_LoggedIn() {
        loginAsStandardUser();
        Assert.assertEquals(driver().findElements(ITEM).size(), 6, "So san pham tren trang");
    }

    @Test(groups = {"regression", "product"}, description = "Sắp xếp giá từ thấp đến cao")
    public void should_SortPricesAscending_When_ChoosingLowToHigh() {
        loginAsStandardUser();
        new Select(driver().findElement(SORT_DROPDOWN)).selectByValue("lohi");

        List<Double> prices = new ArrayList<>();
        for (WebElement price : driver().findElements(ITEM_PRICE)) {
            prices.add(Double.parseDouble(price.getText().replace("$", "")));
        }
        System.out.println("[PRODUCT] prices after sort low->high: " + prices);
        for (int i = 1; i < prices.size(); i++) {
            Assert.assertTrue(prices.get(i - 1) <= prices.get(i),
                    "Gia chua duoc sap xep tang dan: " + prices);
        }
    }

    @Test(groups = {"regression", "product"}, description = "Mở trang chi tiết khi bấm tên sản phẩm")
    public void should_OpenDetailPage_When_ClickingProductName() {
        loginAsStandardUser();
        String name = driver().findElements(ITEM_NAME).get(0).getText();
        driver().findElements(ITEM_NAME).get(0).click();

        waiter().until(ExpectedConditions.urlContains("inventory-item.html"));
        Assert.assertTrue(driver().getCurrentUrl().contains("inventory-item.html"));
        System.out.println("[PRODUCT] opened detail page of: " + name);
    }
}
