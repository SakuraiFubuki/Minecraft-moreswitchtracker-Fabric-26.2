package com.heishandashu.tracker.module.relations;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.RelationNetworking;

public final class RelationModules {
    private RelationModules() {
    }

    public static boolean villagerPoiActive() {
        return TrackerModules.isEnabled("villager_poi_tracking");
    }

    public static boolean zombieAggroActive() {
        return TrackerModules.isEnabled("zombie_aggro_tracking");
    }

    public static boolean dragonAggroActive() {
        return TrackerModules.isEnabled("dragon_aggro_tracking");
    }

    public static final class DragonAggro implements TrackerModule {
        @Override
        public String id() {
            return "dragon_aggro_tracking";
        }

        @Override
        public boolean defaultEnabled() {
            return false;
        }

        @Override
        public void registerCommon() {
            RelationNetworking.registerPayload();
        }

        @Override
        public void registerServer() {
            RelationCollector.init();
        }
    }

    public static final class VillagerPoi implements TrackerModule {
        @Override
        public String id() {
            return "villager_poi_tracking";
        }

        @Override
        public boolean defaultEnabled() {
            return false;
        }

        @Override
        public void registerCommon() {
            RelationNetworking.registerPayload();
        }

        @Override
        public void registerServer() {
            RelationCollector.init();
        }
    }

    public static final class ZombieAggro implements TrackerModule {
        @Override
        public String id() {
            return "zombie_aggro_tracking";
        }

        @Override
        public boolean defaultEnabled() {
            return false;
        }

        @Override
        public void registerCommon() {
            RelationNetworking.registerPayload();
        }

        @Override
        public void registerServer() {
            RelationCollector.init();
        }
    }
}
