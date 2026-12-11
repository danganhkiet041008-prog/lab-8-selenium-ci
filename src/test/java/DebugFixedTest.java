import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Bài 1: bốn test sau khi đã tìm ra nguyên nhân và sửa lỗi. Chạy bằng testng-debug-fixed.xml. */
public class DebugFixedTest extends BaseTest {

    private static final String SAUCE_URL = "https://www.saucedemo.com";
    private static final String DYNAMIC_LOADING_URL = "https://the-internet.herokuapp.com/dynamic_loading/1";

    private static final By FINISH = By.id("finish");
    private static final By START_BUTTON = By.cssSelector("#start button");

    @Test(priority = 1, description = "ĐÃ SỬA lỗi 1: dùng đúng id user-name")
    public void debug1_Fixed_CorrectLocator() {
        driver.get(SAUCE_URL);
        WebElement username = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));
        username.sendKeys("standard_user");
        System.out.println("[DEBUG] typed value = " + username.getAttribute("value"));
        Assert.assertEquals(username.getAttribute("value"), "standard_user");
    }

    @Test(priority = 2, description = "ĐÃ SỬA lỗi 2: bấm Start rồi chờ #finish hiển thị mới đọc")
    public void debug2_Fixed_WaitUntilVisible() {
        driver.get(DYNAMIC_LOADING_URL);
        driver.findElement(START_BUTTON).click();
        WebElement finish = new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(FINISH));
        System.out.println("[DEBUG] #finish text = " + finish.getText());
        Assert.assertEquals(finish.getText(), "Hello World!");
    }

    @Test(priority = 3, description = "ĐÃ SỬA lỗi 3: dùng đúng URL")
    public void debug3_Fixed_CorrectUrl() {
        driver.get(SAUCE_URL);
        Assert.assertEquals(driver.getTitle(), "Swag Labs");
    }

    @Test(priority = 4, description = "ĐÃ SỬA lỗi 4: chờ đủ lâu (15 giây) cho trang load chậm")
    public void debug4_Fixed_LongerWait() {
        driver.get(DYNAMIC_LOADING_URL);
        driver.findElement(START_BUTTON).click();

        long start = System.currentTimeMillis();
        WebElement finish = new WebDriverWait(driver, Duration.ofSeconds(15))
                .withMessage("Noi dung 'Hello World!' khong xuat hien sau 15 giay")
                .until(ExpectedConditions.visibilityOfElementLocated(FINISH));
        System.out.println("[DEBUG] element appeared after " + (System.currentTimeMillis() - start) + " ms");
        Assert.assertTrue(finish.isDisplayed());
    }
}
