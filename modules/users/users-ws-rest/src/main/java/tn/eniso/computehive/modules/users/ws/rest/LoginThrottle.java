package tn.eniso.computehive.modules.users.ws.rest;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class LoginThrottle {

    private static final int MAX_ATTEMPTS = 5;

    private static final Duration WINDOW =
        Duration.ofMinutes(15);

    private static final Duration BLOCK_DURATION =
        Duration.ofMinutes(15);

    private final ConcurrentMap<String, Attempt> attempts =
        new ConcurrentHashMap<>();

    public boolean isBlocked(String key) {
        Instant now = Instant.now();

        Attempt attempt = attempts.get(key);

        if (attempt == null) {
            return false;
        }

        synchronized (attempt) {
            if (attempt.blockedUntil != null) {
                if (now.isBefore(attempt.blockedUntil)) {
                    return true;
                }

                attempts.remove(key, attempt);
                return false;
            }

            if (Duration.between(
                attempt.windowStartedAt,
                now
            ).compareTo(WINDOW) >= 0) {
                attempts.remove(key, attempt);
                return false;
            }

            return attempt.failures >= MAX_ATTEMPTS;
        }
    }

    public void recordFailure(String key) {
        Instant now = Instant.now();

        Attempt attempt = attempts.computeIfAbsent(
            key,
            ignored -> new Attempt(now)
        );

        synchronized (attempt) {
            if (attempt.blockedUntil != null
                && now.isBefore(attempt.blockedUntil)) {
                return;
            }

            if (Duration.between(
                attempt.windowStartedAt,
                now
            ).compareTo(WINDOW) >= 0) {
                attempt.windowStartedAt = now;
                attempt.failures = 0;
                attempt.blockedUntil = null;
            }

            attempt.failures++;

            if (attempt.failures >= MAX_ATTEMPTS) {
                attempt.blockedUntil = now.plus(BLOCK_DURATION);
            }
        }
    }

    public void recordSuccess(String key) {
        attempts.remove(key);
    }

    private static final class Attempt {

        private Instant windowStartedAt;

        private int failures;

        private Instant blockedUntil;

        private Attempt(Instant now) {
            this.windowStartedAt = now;
            this.failures = 0;
        }
    }
}
