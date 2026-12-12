package minnseong.temporal.hello;

import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.failure.ActivityFailure;
import io.temporal.failure.ApplicationFailure;
import io.temporal.workflow.Workflow;
import java.time.Duration;

public class SayHelloWorkflowImpl implements SayHelloWorkflow {

    private final GreetActivities activities = Workflow.newActivityStub(
            GreetActivities.class,
            ActivityOptions.newBuilder()
                    .setStartToCloseTimeout(Duration.ofSeconds(10))
                    .setRetryOptions(RetryOptions.newBuilder()
                            .setMaximumAttempts(5)
                            .setInitialInterval(Duration.ofSeconds(1))
                            .setDoNotRetry(ApplicationFailure.class.getName())
                            .build())
                    .build()
    );

    @Override
    public String sayHello(String name) {
        try {
            return activities.greet(name);
        } catch (ActivityFailure e) {
            Throwable cause = e.getCause();
            if (cause instanceof ApplicationFailure af && af.isNonRetryable()) {
                throw e;
            }
            return "[FAILED after retries] " + cause.getMessage();
        }
    }
}
