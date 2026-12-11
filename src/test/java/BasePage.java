import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Lớp cha của các Page Object: gom các thao tác dùng Explicit Wait và xử lý exception.
 * Test chỉ gọi các method nghiệp vụ của page, không tự viết wait hay try-catch.
 */
public abstract class BasePage {

    public static final String BASE_URL = "https://www.saucedemo.com";
    private static final int MAX_RETRY = 2;

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /** Chờ element hiển thị rồi mới trả về (Explicit Wait). */
    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Chờ element bấm được rồi click. Nếu element bị "cũ" (StaleElementReferenceException)
     * vì trang vừa render lại thì tìm lại và thử lại tối đa MAX_RETRY lần.
     */
    protected void click(By locator) {
        for (int attempt = 1; ; attempt++) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
                log("click " + locator);
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt > MAX_RETRY) {
                    throw e;
                }
                log("[RETRY] stale element tai " + locator + ", tim lai (lan " + attempt + ")");
            }
        }
    }

    protected void type(By locator, String text) {
        WebElement element = waitVisible(locator);
        element.clear();
        element.sendKeys(text);
        log("type '" + text + "' vao " + locator);
    }

    protected String textOf(By locator) {
        return waitVisible(locator).getText();
    }

    protected List<String> textsOf(By locator) {
        List<String> texts = new ArrayList<>();
        for (WebElement element : driver.findElements(locator)) {
            texts.add(element.getText());
        }
        return texts;
    }

    /** Kiểm tra element có tồn tại không, không ném exception (bắt NoSuchElementException). */
    protected boolean isPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected void log(String message) {
        System.out.println("[PAGE] " + getClass().getSimpleName() + ": " + message);
    }
}
