import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.testng.ISuite;
import org.testng.ISuiteListener;

/** Đo và in tổng thời gian chạy của mỗi suite, dùng để so sánh chạy tuần tự và chạy song song. */
public class SuiteTimingListener implements ISuiteListener {

    private final Map<String, Long> startTimes = new ConcurrentHashMap<>();

    @Override
    public void onStart(ISuite suite) {
        startTimes.put(suite.getName(), System.nanoTime());
        System.out.println("[TIMING] Suite '" + suite.getName() + "' started");
    }

    @Override
    public void onFinish(ISuite suite) {
        Long start = startTimes.get(suite.getName());
        if (start != null) {
            double seconds = (System.nanoTime() - start) / 1_000_000_000.0;
            System.out.printf("[TIMING] Suite '%s' finished in %.2f seconds%n", suite.getName(), seconds);
        }
    }
}
