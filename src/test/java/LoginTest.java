import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Bài 3: các test login, gán group login / smoke / regression. */
public class LoginTest extends BaseTest {

    @Test(groups = {"smoke", "login"}, description = "Login thành công")
    public void should_LoginSuccessfully_When_UsingValidAccount() {
        loginAsStandardUser();
        Assert.assertTrue(driver().getCurrentUrl().contains("/inventory.html"));
    }

    @Test(groups = {"regression", "login"}, description = "Sai mật khẩu")
    public void should_ShowError_When_PasswordIsWrong() {
        openLoginPage();
        login("standard_user", "wrong_password");
        String error = waiter().until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)).getText();
        Assert.assertTrue(error.contains("Username and password do not match any user"), error);
    }

    @Test(groups = {"regression", "login"}, description = "Tài khoản bị khóa")
    public void should_ShowLockedOutError_When_UserIsLockedOut() {
        openLoginPage();
        login("locked_out_user", "secret_sauce");
        String error = waiter().until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)).getText();
        Assert.assertTrue(error.contains("Sorry, this user has been locked out."), error);
    }

    @Test(groups = {"regression", "login"}, description = "Để trống username")
    public void should_ShowRequiredError_When_UsernameIsEmpty() {
        openLoginPage();
        login("", "secret_sauce");
        String error = waiter().until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)).getText();
        Assert.assertTrue(error.contains("Username is required"), error);
        Assert.assertTrue(driver().findElements(By.className("inventory_list")).isEmpty(),
                "Khong duoc vao trang san pham");
    }
}
