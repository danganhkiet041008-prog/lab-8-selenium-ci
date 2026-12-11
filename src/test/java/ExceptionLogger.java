import java.util.function.Supplier;

import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.UnhandledAlertException;
import org.openqa.selenium.WebDriverException;

/**
 * Tiện ích chung để bắt và log exception của Selenium cho dễ đọc:
 * đổi thông báo kỹ thuật dài dòng thành một dòng thân thiện, kèm gợi ý xử lý.
 */
public final class ExceptionLogger {

    private ExceptionLogger() {
    }

    /** Thông báo thân thiện, cho biết chuyện gì xảy ra và nên làm gì. */
    public static String friendlyMessage(Throwable t, String context) {
        if (t instanceof NoSuchElementException) {
            return "Khong tim thay element khi " + context + ". Kiem tra lai locator (mo DevTools de doi chieu).";
        }
        if (t instanceof TimeoutException) {
            return "Het thoi gian cho khi " + context + ". Element chua xuat hien/chua san sang, hay trang qua cham.";
        }
        if (t instanceof ElementNotInteractableException) {
            return "Khong the thao tac khi " + context + ". Element dang bi an, bi che hoac bi vo hieu hoa.";
        }
        if (t instanceof StaleElementReferenceException) {
            return "Element da cu khi " + context + ". Trang da thay doi (refresh/render lai), can tim lai element.";
        }
        if (t instanceof UnhandledAlertException) {
            String alertText = ((UnhandledAlertException) t).getAlertText();
            return "Co hop thoai alert bat ngo khi " + context + " (noi dung: '" + alertText + "'). Phai accept/dismiss alert truoc.";
        }
        if (t instanceof WebDriverException) {
            return "Loi WebDriver khi " + context + ". Xem dong dau cua thong bao ben duoi de biet chi tiet.";
        }
        return "Loi khong xac dinh khi " + context + ": " + t.getClass().getSimpleName();
    }

    /** In ra một khối log gọn: tên exception, thông báo thân thiện và dòng đầu của thông báo gốc. */
    public static void log(Throwable t, String context) {
        System.out.println("[EXCEPTION] " + t.getClass().getSimpleName());
        System.out.println("[FRIENDLY ] " + friendlyMessage(t, context));
        System.out.println("[DETAIL   ] " + firstLine(t));
    }

    /**
     * Chạy action; nếu Selenium ném exception thì log đẹp rồi chạy hành động phục hồi (recovery).
     * Chỉ dùng khi thật sự có cách phục hồi hợp lý, nếu không thì nên để test fail ngay.
     */
    public static <T> T tryOrRecover(String context, Supplier<T> action, Supplier<T> recovery) {
        try {
            return action.get();
        } catch (WebDriverException e) {      // mọi exception của Selenium đều kế thừa WebDriverException
            log(e, context);
            System.out.println("[RECOVERY ] " + context + " -> thuc hien hanh dong phuc hoi");
            return recovery.get();
        }
    }

    public static String firstLine(Throwable t) {
        String message = t.getMessage();
        return (message == null) ? "(no message)" : message.split("\n")[0];
    }
}
