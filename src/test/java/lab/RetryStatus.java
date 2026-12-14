package lab;

import io.qameta.allure.listener.TestLifecycleListener;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.TestResult;

public final class RetryStatus implements TestLifecycleListener {
    // TestNG marks a failed attempt as SKIP when a retry is scheduled.
    static final ThreadLocal<String> RETRIED = new ThreadLocal<>();

    @Override
    public void beforeTestWrite(TestResult result) {
        if (result.getStatus() == Status.SKIPPED && result.getFullName().equals(RETRIED.get())) {
            result.setStatus(Status.FAILED);
        }
        RETRIED.remove();
    }
}
