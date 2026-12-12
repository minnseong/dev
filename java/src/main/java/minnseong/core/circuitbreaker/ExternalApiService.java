package minnseong.core.circuitbreaker;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalApiService {

    private final ExternalApiClient externalApiClient;

    @CircuitBreaker(name = "externalApi", fallbackMethod = "fallback")
    public ExternalApiResponse fetchData() {
        return externalApiClient.call();
    }

    private ExternalApiResponse fallback(CallNotPermittedException e) {
        log.warn("circuit OPEN — request blocked");
        return new ExternalApiResponse("fallback: circuit is OPEN", true);
    }

    private ExternalApiResponse fallback(ExternalApiException e) {
        log.warn("external call failed: {}", e.getMessage());
        return new ExternalApiResponse("fallback: " + e.getMessage(), true);
    }

    private ExternalApiResponse fallback(Throwable e) {
        log.warn("unexpected error: {}", e.getMessage());
        return new ExternalApiResponse("fallback: " + e.getMessage(), true);
    }
}
