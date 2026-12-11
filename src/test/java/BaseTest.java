import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Lớp cha dùng chung: mở trình duyệt trước mỗi test, đóng sau mỗi test.
 * Tên trình duyệt lấy từ parameter "browser" trong testng.xml (mặc định chrome).
 */
public abstract class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String browserName;

    @Parameters({"browser", "headless"})
    @BeforeMethod
    public void setUp(@Optional("chrome") String browser, @Optional("false") String headless) {
        browserName = browser;
        System.out.println("[SETUP] browser=" + browser + ", headless=" + headless);
        driver = DriverFactory.create(browser, Boolean.parseBoolean(headless));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver == null) {
            return;
        }
        if (result.getStatus() == ITestResult.FAILURE) {
            // Kỹ thuật debug: ghi lại URL hiện tại và chụp ảnh ngay lúc test fail
            System.out.println("[FAILED] " + result.getName() + " | url = " + currentUrlSafely());
            ScreenshotUtil.take(driver, "FAILED-" + browserName + "-" + result.getName());
        }
        driver.quit();
    }

    private String currentUrlSafely() {
        try {
            return driver.getCurrentUrl();
        } catch (RuntimeException e) {
            return "(cannot read url: " + e.getClass().getSimpleName() + ")";
        }
    }
}
