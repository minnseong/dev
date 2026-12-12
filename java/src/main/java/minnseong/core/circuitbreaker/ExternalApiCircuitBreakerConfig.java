package minnseong.core.circuitbreaker;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ExternalApiCircuitBreakerConfig {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @EventListener(ApplicationReadyEvent.class)
    public void registerEventListeners() {
        circuitBreakerRegistry.circuitBreaker("externalApi")
                .getEventPublisher()
                .onStateTransition(e -> log.info("state transition  {} → {}",
                        e.getStateTransition().getFromState(),
                        e.getStateTransition().getToState()));
    }
}
