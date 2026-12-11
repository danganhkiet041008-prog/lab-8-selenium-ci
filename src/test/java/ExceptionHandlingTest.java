import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.UnhandledAlertException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Bài 2: cố tình tạo ra 5 exception phổ biến của Selenium, xác nhận bằng assertThrows,
 * in thông báo thân thiện bằng ExceptionLogger và thực hiện hành động phục hồi.
 */
public class ExceptionHandlingTest extends BaseTest {

    private static final String LOGIN_URL = "https://the-internet.herokuapp.com/login";
    private static final String DYNAMIC_LOADING_URL = "https://the-internet.herokuapp.com/dynamic_loading/1";
    private static final String ADD_REMOVE_URL = "https://the-internet.herokuapp.com/add_remove_elements/";
    private static final String ALERT_URL = "https://the-internet.herokuapp.com/javascript_alerts";

    private static final By START_BUTTON = By.cssSelector("#start button");
    private static final By FINISH = By.id("finish");

    // ---------- 1. NoSuchElementException: tìm element không tồn tại ----------
    @Test(priority = 1, description = "NoSuchElementException: sai locator, phục hồi bằng locator đúng")
    public void should_RecoverWithCorrectLocator_When_NoSuchElementException() {
        driver.get(LOGIN_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));

        // Cố tình tạo exception
        Assert.assertThrows(NoSuchElementException.class, () -> driver.findElement(By.id("usernme")));

        // Bắt, log thân thiện, phục hồi bằng cách tìm lại với locator đúng
        String typed = ExceptionLogger.tryOrRecover("tim o username bang id sai 'usernme'",
                () -> {
                    driver.findElement(By.id("usernme")).sendKeys("tomsmith");
                    return "khong-the-den-day";
                },
                () -> {
                    WebElement username = driver.findElement(By.id("username"));
                    username.sendKeys("tomsmith");
                    return username.getAttribute("value");
                });
        Assert.assertEquals(typed, "tomsmith");
    }

    // ---------- 2. TimeoutException: chờ element quá thời gian ----------
    @Test(priority = 2, description = "TimeoutException: chờ quá ngắn, phục hồi bằng cách chờ lâu hơn")
    public void should_RecoverWithLongerWait_When_TimeoutException() {
        driver.get(DYNAMIC_LOADING_URL);
        driver.findElement(START_BUTTON).click();

        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(1));
        // Cố tình tạo exception: nội dung cần khoảng 5 giây mới xuất hiện
        Assert.assertThrows(TimeoutException.class,
                () -> shortWait.until(ExpectedConditions.visibilityOfElementLocated(FINISH)));

        String text = ExceptionLogger.tryOrRecover("cho #finish hien thi trong 1 giay",
                () -> shortWait.until(ExpectedConditions.visibilityOfElementLocated(FINISH)).getText(),
                () -> new WebDriverWait(driver, Duration.ofSeconds(15))
                        .until(ExpectedConditions.visibilityOfElementLocated(FINISH)).getText());
        Assert.assertEquals(text, "Hello World!");
    }

    // ---------- 3. ElementNotInteractableException: element bị ẩn ----------
    @Test(priority = 3, description = "ElementNotInteractableException: click element đang ẩn, phục hồi bằng cách kích hoạt rồi chờ")
    public void should_RecoverByWaiting_When_ElementNotInteractable() {
        driver.get(DYNAMIC_LOADING_URL);

        // Cố tình tạo exception: #finish có trong DOM nhưng đang bị ẩn
        Assert.assertThrows(ElementNotInteractableException.class, () -> driver.findElement(FINISH).click());

        String text = ExceptionLogger.tryOrRecover("click vao #finish dang bi an",
                () -> {
                    driver.findElement(FINISH).click();
                    return "khong-the-den-day";
                },
                () -> {
                    driver.findElement(START_BUTTON).click();   // làm cho element xuất hiện trước
                    return new WebDriverWait(driver, Duration.ofSeconds(15))
                            .until(ExpectedConditions.visibilityOfElementLocated(FINISH)).getText();
                });
        Assert.assertEquals(text, "Hello World!");
    }

    // ---------- 4. StaleElementReferenceException: element đã bị thay đổi trong DOM ----------
    @Test(priority = 4, description = "StaleElementReferenceException: refresh trang rồi dùng element cũ, phục hồi bằng cách tìm lại")
    public void should_RecoverByRefinding_When_StaleElementReference() {
        driver.get(ADD_REMOVE_URL);
        By addButtonLocator = By.xpath("//button[normalize-space()='Add Element']");
        WebElement addButton = wait.until(ExpectedConditions.visibilityOfElementLocated(addButtonLocator));

        driver.navigate().refresh();   // DOM được tạo lại, tham chiếu cũ hết hiệu lực

        // Cố tình tạo exception
        Assert.assertThrows(StaleElementReferenceException.class, addButton::click);

        int deleteButtons = ExceptionLogger.tryOrRecover("click nut Add bang tham chieu cu sau khi refresh",
                () -> {
                    addButton.click();
                    return -1;
                },
                () -> {
                    driver.findElement(addButtonLocator).click();   // tìm lại element mới
                    return driver.findElements(By.cssSelector("button.added-manually")).size();
                });
        Assert.assertEquals(deleteButtons, 1);
    }

    // ---------- 5. UnhandledAlertException: alert bất ngờ xuất hiện ----------
    @Test(priority = 5, description = "UnhandledAlertException: thao tác khi alert đang mở, phục hồi bằng cách xử lý alert đúng cách")
    public void should_HandleAlertProperly_When_UnhandledAlertException() {
        driver.get(ALERT_URL);
        By jsAlertButton = By.xpath("//button[text()='Click for JS Alert']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(jsAlertButton)).click();

        // Cố tình tạo exception: alert đang mở mà vẫn thao tác tiếp trên trang
        UnhandledAlertException ex = Assert.expectThrows(UnhandledAlertException.class, () -> driver.getTitle());
        ExceptionLogger.log(ex, "thao tac tren trang khi alert dang mo");

        // Phục hồi: mở lại alert và xử lý đúng cách (chờ alert -> đọc nội dung -> accept)
        wait.until(ExpectedConditions.visibilityOfElementLocated(jsAlertButton)).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        System.out.println("[RECOVERY ] alert text = " + alert.getText());
        alert.accept();

        String result = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("result"))).getText();
        System.out.println("[RECOVERY ] result = " + result);
        Assert.assertTrue(result.contains("clicked an alert"), "Ket qua sau khi accept alert: " + result);
    }
}
