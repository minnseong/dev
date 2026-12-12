package minnseong.temporal.hello;

import io.temporal.activity.Activity;
import io.temporal.failure.ApplicationFailure;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class GreetActivitiesImpl implements GreetActivities {

    // 워크플로우 ID별 시도 횟수 추적 (데모용)
    private static final ConcurrentHashMap<String, AtomicInteger> attemptMap = new ConcurrentHashMap<>();

    @Override
    public String greet(String name) {
        // 비즈니스 규칙 위반: non-retryable failure
        if (name == null || name.isBlank()) {
            throw ApplicationFailure.newNonRetryableFailure(
                    "Name must not be empty", "ValidationError");
        }

        String workflowId = Activity.getExecutionContext().getInfo().getWorkflowId();
        int attempt = attemptMap
                .computeIfAbsent(workflowId, k -> new AtomicInteger(0))
                .incrementAndGet();

        System.out.printf("[Activity] greet() attempt=%d workflowId=%s name=%s%n",
                attempt, workflowId, name);

        // 처음 2번은 일시적 오류 → Temporal이 자동 retry
        if (attempt <= 2) {
            throw new RuntimeException("External service unavailable (attempt " + attempt + ")");
        }

        return "Hello " + name + "! (succeeded after " + attempt + " attempts)";
    }
}
