package com.heishandashu.tracker.module;

public interface TrackerModule {
    String id();

    boolean defaultEnabled();

    default void registerCommon() {
    }

    default void registerServer() {
    }

    default void onEnabledChanged(boolean enabled) {
    }
}
