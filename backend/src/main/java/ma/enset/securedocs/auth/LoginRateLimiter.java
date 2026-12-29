package ma.enset.securedocs.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * V2 (V-07): limite les connexions ratees par compte. Au-dela du seuil et pendant
 * la fenetre, la connexion repond 429. En memoire, un seul noeud (usage local).
 */
@Component
public class LoginRateLimiter {

    private final int maxFailures;
    private final Duration window;
    private final Map<String, Counter> counters = new ConcurrentHashMap<>();

    public LoginRateLimiter(
            @Value("${login.max-failures:5}") int maxFailures,
            @Value("${login.window:PT5M}") Duration window) {
        this.maxFailures = maxFailures;
        this.window = window;
    }

    public synchronized boolean isBlocked(String key) {
        Counter c = counters.get(key);
        if (c == null) {
            return false;
        }
        if (c.windowEnd.isBefore(Instant.now())) {
            counters.remove(key);
            return false;
        }
        return c.failures >= maxFailures;
    }

    public synchronized void recordFailure(String key) {
        Instant now = Instant.now();
        Counter c = counters.get(key);
        if (c == null || c.windowEnd.isBefore(now)) {
            c = new Counter(now.plus(window));
            counters.put(key, c);
        }
        c.failures++;
    }

    public synchronized void reset(String key) {
        counters.remove(key);
    }

    private static final class Counter {
        private final Instant windowEnd;
        private int failures;

        private Counter(Instant windowEnd) {
            this.windowEnd = windowEnd;
        }
    }
}
