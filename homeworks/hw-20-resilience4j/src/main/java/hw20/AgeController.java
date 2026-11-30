package hw20;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig.SlidingWindowType;
import io.github.resilience4j.decorators.Decorators;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AgeController {

    private final RateLimiter perSecond = RateLimiter.of("perSecond", RateLimiterConfig.custom()
            .limitForPeriod(20)
            .limitRefreshPeriod(Duration.ofSeconds(1))
            .timeoutDuration(Duration.ZERO)
            .build());

    private final RateLimiter perMinute = RateLimiter.of("perMinute", RateLimiterConfig.custom()
            .limitForPeriod(30)
            .limitRefreshPeriod(Duration.ofSeconds(60))
            .timeoutDuration(Duration.ZERO)
            .build());

    private final CircuitBreaker circuitBreaker = CircuitBreaker.of("age", CircuitBreakerConfig.custom()
            .slidingWindowType(SlidingWindowType.TIME_BASED)
            .slidingWindowSize(10)
            .failureRateThreshold(50)
            .minimumNumberOfCalls(10)
            .build());

    @GetMapping("/age")
    public int age(@RequestParam long id) {
        return Decorators.ofSupplier(() -> randomAge(id))
                .withCircuitBreaker(circuitBreaker)
                .withRateLimiter(perMinute)
                .withRateLimiter(perSecond)
                .get();
    }

    private int randomAge(long id) {
        if (id < 1) {
            throw new IllegalArgumentException("id must be positive");
        }
        return ThreadLocalRandom.current().nextInt(1, 101);
    }
}
