package com.heishandashu.moreswitches.config;

public enum HealthBarCategory {
    MONSTER("monster"),
    VILLAGER("villager"),
    GOLEM("golem"),
    ANIMAL("animal");

    private final String id;

    private HealthBarCategory(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }
}
