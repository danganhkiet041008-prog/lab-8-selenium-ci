import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Chụp ảnh trình duyệt, lưu vào thư mục screenshots/ ở thư mục gốc project. */
public final class ScreenshotUtil {

    private ScreenshotUtil() {
    }

    public static Path take(WebDriver driver, String fileName) {
        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path folder = Paths.get("screenshots");
            Files.createDirectories(folder);
            Path target = folder.resolve(fileName + ".png");
            Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Screenshot saved: " + target.toAbsolutePath());
            return target;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot save screenshot " + fileName, e);
        }
    }
}
