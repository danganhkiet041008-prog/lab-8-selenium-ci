import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

/**
 * Bài 1: bốn test CỐ TÌNH SAI để thực hành debug. Cả bốn đều fail,
 * mỗi test minh họa một nhóm lỗi: sai locator, click khi chưa sẵn sàng, sai URL, trang load chậm.
 * Chạy bằng testng-debug-broken.xml.
 */
public class DebugBrokenTest extends BaseTest {

    private static final String SAUCE_URL = "https://www.saucedemo.com";
    private static final String DYNAMIC_LOADING_URL = "https://the-internet.herokuapp.com/dynamic_loading/1";

    @Test(priority = 1, description = "LỖI 1 (cố tình): sai locator, thiếu chữ a trong user-name")
    public void debug1_WrongLocator_ShouldFailWithNoSuchElementException() {
        driver.get(SAUCE_URL);
        System.out.println("[DEBUG] url = " + driver.getCurrentUrl() + " | title = " + driver.getTitle());
        pauseToObserve(1500);   // TẠM THỜI: chỉ để nhìn trang bằng mắt, xóa khi debug xong

        // Kỹ thuật in thông tin element: đếm số element khớp trước khi thao tác
        int matches = driver.findElements(By.id("user-nme")).size();
        System.out.println("[DEBUG] elements matching id 'user-nme' = " + matches);

        // Đặt breakpoint ở dòng dưới, chạy Debug rồi mở DevTools đối chiếu id thật của ô nhập
        driver.findElement(By.id("user-nme")).sendKeys("standard_user");
    }

    @Test(priority = 2, description = "LỖI 2 (cố tình): click vào element đang bị ẩn (chưa sẵn sàng)")
    public void debug2_ClickWhenNotReady_ShouldFailWithElementNotInteractable() {
        driver.get(DYNAMIC_LOADING_URL);

        WebElement finish = driver.findElement(By.id("finish"));
        System.out.println("[DEBUG] #finish displayed = " + finish.isDisplayed()
                + " | enabled = " + finish.isEnabled());   // displayed = false: đang bị ẩn
        pauseToObserve(1500);

        finish.click();   // element có trong DOM nhưng chưa hiển thị nên không thao tác được
    }

    @Test(priority = 3, description = "LỖI 3 (cố tình): sai URL, thiếu chữ o ở đuôi .com")
    public void debug3_WrongUrl_ShouldFailWithWebDriverException() {
        String url = "https://www.saucedemo.cm";
        System.out.println("[DEBUG] about to open url = " + url);
        driver.get(url);
        System.out.println("[DEBUG] this line is never reached");
    }

    @Test(priority = 4, description = "LỖI 4 (cố tình): trang load chậm nhưng chỉ chờ 2 giây")
    public void debug4_SlowPage_ShouldFailWithTimeoutException() {
        driver.get(DYNAMIC_LOADING_URL);
        driver.findElement(By.cssSelector("#start button")).click();

        long start = System.currentTimeMillis();
        try {
            // Nội dung chỉ xuất hiện sau khoảng 5 giây nhưng ở đây chỉ chờ 2 giây
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")));
        } finally {
            System.out.println("[DEBUG] waited " + (System.currentTimeMillis() - start) + " ms");
        }
    }

    /** Thread.sleep chỉ dùng tạm để quan sát khi debug, không dùng trong test thật. */
    private void pauseToObserve(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
