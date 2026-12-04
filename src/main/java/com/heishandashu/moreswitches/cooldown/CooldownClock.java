package com.heishandashu.moreswitches.cooldown;

public final class CooldownClock {
    private final long windowMillis;
    private long blockedUntil;

    public CooldownClock(long windowMillis) {
        if (windowMillis <= 0L) {
            throw new IllegalArgumentException("cooldown window must be positive: " + windowMillis);
        } else {
            this.windowMillis = windowMillis;
        }
    }

    public boolean blockIfCooling(long nowMillis) {
        if (nowMillis < this.blockedUntil) {
            return true;
        } else {
            this.blockedUntil = nowMillis + this.windowMillis;
            return false;
        }
    }

    public int remainingSeconds(long nowMillis) {
        long remaining = this.blockedUntil - nowMillis;
        return remaining <= 0L ? 0 : (int)((remaining + 999L) / 1000L);
    }

    public void reset() {
        this.blockedUntil = 0L;
    }

    public long windowMillis() {
        return this.windowMillis;
    }
}
