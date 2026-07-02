package org.arlanto.retry;

import org.springframework.stereotype.Component;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class ExponentialBackoff  implements BackoffStrategy{

    public long getDelay(int attempt,
                         RetryPolicy policy) {

        long delay = policy.getInitialDelay()
                * (1L << (attempt - 1));

        delay = Math.min(delay,
                policy.getMaxDelay());

        // Add random jitter (0–1000 ms)
        long jitter = ThreadLocalRandom.current()
                .nextLong(1000);

        return delay + jitter;
    }
}
