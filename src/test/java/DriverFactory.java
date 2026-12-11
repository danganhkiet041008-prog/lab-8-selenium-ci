import io.github.bonigarcia.wdm.WebDriverManager;

import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Factory đơn giản: nhận tên trình duyệt (chrome / firefox / edge) và trả về WebDriver tương ứng.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create(String browser, boolean headless) {
        String name = (browser == null) ? "chrome" : browser.trim().toLowerCase();
        WebDriver driver;

        switch (name) {
            case "chrome":
                driver = createChrome(headless);
                break;
            case "firefox":
                driver = createFirefox(headless);
                break;
            case "edge":
                driver = createEdge(headless);
                break;
            default:
                throw new IllegalArgumentException(
                        "Unsupported browser: '" + browser + "'. Use chrome, firefox or edge.");
        }

        // Chạy có giao diện thì phóng to cửa sổ; chạy headless thì đặt kích thước cố định
        if (headless) {
            driver.manage().window().setSize(new Dimension(1920, 1080));
        } else {
            driver.manage().window().maximize();
        }
        return driver;
    }

    private static WebDriver createChrome(boolean headless) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.setExperimentalOption("prefs", passwordPrefs());
        if (headless) {
            options.addArguments("--headless=new");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver createEdge(boolean headless) {
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--disable-notifications");
        options.setExperimentalOption("prefs", passwordPrefs());
        if (headless) {
            options.addArguments("--headless=new");
        }
        return new EdgeDriver(options);
    }

    private static WebDriver createFirefox(boolean headless) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        return new FirefoxDriver(options);
    }

    /** Tắt cửa sổ lưu / cảnh báo mật khẩu của Chrome và Edge (nếu không nó che mất trang sau khi login). */
    private static Map<String, Object> passwordPrefs() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        return prefs;
    }
}
