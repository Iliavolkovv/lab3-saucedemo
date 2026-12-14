package lab;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public final class Retry implements IRetryAnalyzer {
    private final ConcurrentHashMap<String, Integer> failures = new ConcurrentHashMap<>();

    @Override
    public boolean retry(ITestResult result) {
        String key = result.getMethod().getQualifiedName() + Arrays.deepToString(result.getParameters());
        boolean repeat = failures.merge(key, 1, Integer::sum) <= 2;
        if (repeat) RetryStatus.RETRIED.set(result.getMethod().getQualifiedName());
        return repeat;
    }
}
