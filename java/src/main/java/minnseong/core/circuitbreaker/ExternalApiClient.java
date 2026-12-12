package minnseong.core.circuitbreaker;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Component
public class ExternalApiClient {

    private static final double FAILURE_RATE   = 0.6;
    private static final double SLOW_CALL_RATE = 0.2;
    private static final long   SLOW_CALL_MS   = 2_100L;

    public ExternalApiResponse call() {
        maybeSimulateSlow();
        maybeSimulateFailure();

        String data = "payload-" + System.nanoTime();
        log.info("call succeeded  data={}", data);
        return new ExternalApiResponse(data, false);
    }

    private void maybeSimulateSlow() {
        if (ThreadLocalRandom.current().nextDouble() < SLOW_CALL_RATE) {
            log.info("simulating slow call ({}ms)", SLOW_CALL_MS);
            try {
                Thread.sleep(SLOW_CALL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void maybeSimulateFailure() {
        if (ThreadLocalRandom.current().nextDouble() < FAILURE_RATE) {
            log.warn("simulating failure");
            throw new ExternalApiException("External API returned HTTP 500");
        }
    }
}
