package com.heishandashu.tracker.client.diagnostic;

import com.heishandashu.tracker.TrackerMod;
import java.util.Map.Entry;

public final class RenderWatchdog {
    private static final long STALL_MILLIS = 8000L;
    private static final long POLL_MILLIS = 2000L;
    private static volatile long lastBeat = System.currentTimeMillis();
    private static volatile boolean started;
    private static int dumps;

    private RenderWatchdog() {
    }

    public static void beat() {
        lastBeat = System.currentTimeMillis();
    }

    public static void start() {
        if (!started) {
            started = true;
            Thread thread = new Thread(RenderWatchdog::loop, "moreswitchtracker-watchdog");
            thread.setDaemon(true);
            thread.start();
        }
    }

    private static void loop() {
        while (true) {
            try {
                Thread.sleep(2000L);
            } catch (InterruptedException var2) {
                return;
            }

            long stall = System.currentTimeMillis() - lastBeat;
            if (stall >= 8000L) {
                lastBeat = System.currentTimeMillis();
                if (dumps++ < 3) {
                    dump(stall);
                }
            }
        }
    }

    private static void dump(long stallMillis) {
        StringBuilder builder = new StringBuilder();
        builder.append("render thread has not rendered for ").append(stallMillis).append(" ms -- dumping thread stacks\n");

        for (Entry<Thread, StackTraceElement[]> entry : Thread.getAllStackTraces().entrySet()) {
            Thread thread = entry.getKey();
            builder.append("\n\"").append(thread.getName()).append("\" state=").append(thread.getState()).append('\n');

            for (StackTraceElement element : entry.getValue()) {
                builder.append("    at ").append(element).append('\n');
            }
        }

        TrackerMod.LOGGER.warn("[tracker] {}", builder);
    }
}
