package hw20;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AgeControllerTest {

    private final AgeController controller = new AgeController();

    @Test
    void notMoreThan20RequestsPerSecond() {
        int success = 0;
        int rejected = 0;
        for (int i = 0; i < 50; i++) {
            try {
                controller.age(1);
                success++;
            } catch (RequestNotPermitted e) {
                rejected++;
            }
        }

        assertThat(success).isEqualTo(20);
        assertThat(rejected).isEqualTo(30);
    }

    @Test
    void notMoreThan30RequestsPerMinute() throws InterruptedException {
        int success = 0;
        int rejected = 0;
        for (int batch = 0; batch < 4; batch++) {
            for (int i = 0; i < 15; i++) {
                try {
                    controller.age(1);
                    success++;
                } catch (RequestNotPermitted e) {
                    rejected++;
                }
            }
            Thread.sleep(1100);
        }

        assertThat(success).isEqualTo(30);
        assertThat(rejected).isEqualTo(30);
    }

    @Test
    void notExecutedWhenHalfOfRequestsFailed() {
        int failed = 0;
        for (int i = 0; i < 5; i++) {
            try {
                controller.age(0);
            } catch (IllegalArgumentException e) {
                failed++;
            }
            controller.age(1);
        }

        assertThat(failed).isEqualTo(5);
        assertThatThrownBy(() -> controller.age(1))
                .isInstanceOf(CallNotPermittedException.class);
    }
}
