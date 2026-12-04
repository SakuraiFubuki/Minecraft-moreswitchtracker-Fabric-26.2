package com.heishandashu.tracker.client.module;

public interface ClientTrackerModule {
    String id();

    default void registerClient() {
    }

    default void onEnabledChanged(boolean enabled) {
    }
}
