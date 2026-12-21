package com.coffeeshop.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Đếm số lần đăng nhập sai theo tên đăng nhập để chặn dò mật khẩu (brute-force).
 * Khóa theo tên nhập vào (kể cả tên không tồn tại) nên không lộ tài khoản nào có thật.
 */
public class LoginAttemptTracker {
    static final int MAX_ATTEMPTS = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);
    static final Duration LOCK_TIME = Duration.ofMinutes(5);
    private static final int MAX_TRACKED = 10_000;

    private static final class Entry {
        int failures;
        Instant firstFailure;
        Instant lockedUntil;
    }

    private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptTracker() {
        this(Clock.systemUTC());
    }

    public LoginAttemptTracker(Clock clock) {
        this.clock = clock;
    }

    /** @return số giây còn bị khóa, 0 nếu không bị khóa. */
    public long secondsLocked(String key) {
        Entry entry = entries.get(key);
        if (entry == null) {
            return 0;
        }
        synchronized (entry) {
            if (entry.lockedUntil == null) {
                return 0;
            }
            long millis = Duration.between(clock.instant(), entry.lockedUntil).toMillis();
            return millis <= 0 ? 0 : (millis + 999) / 1000;
        }
    }

    public void recordFailure(String key) {
        if (entries.size() > MAX_TRACKED) {
            purgeExpired();
        }
        Entry entry = entries.computeIfAbsent(key, k -> new Entry());
        synchronized (entry) {
            Instant now = clock.instant();
            if (entry.firstFailure == null || now.isAfter(entry.firstFailure.plus(WINDOW))) {
                entry.firstFailure = now;
                entry.failures = 0;
                entry.lockedUntil = null;
            }
            entry.failures++;
            if (entry.failures >= MAX_ATTEMPTS) {
                entry.lockedUntil = now.plus(LOCK_TIME);
                entry.failures = 0;
                entry.firstFailure = null;
            }
        }
    }

    public void recordSuccess(String key) {
        entries.remove(key);
    }

    private void purgeExpired() {
        Instant now = clock.instant();
        entries.entrySet().removeIf(e -> {
            Entry v = e.getValue();
            synchronized (v) {
                boolean lockOver = v.lockedUntil == null || now.isAfter(v.lockedUntil);
                boolean windowOver = v.firstFailure == null || now.isAfter(v.firstFailure.plus(WINDOW));
                return lockOver && windowOver;
            }
        });
    }
}
