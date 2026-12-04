package com.heishandashu.moreswitches.client.healthbar;

import com.heishandashu.moreswitches.config.HealthBarCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;

public final class HealthBarCategoryResolver {
    private HealthBarCategoryResolver() {
    }

    public static HealthBarCategory of(LivingEntity entity) {
        Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        String path = key == null ? "" : key.getPath();
        if (path.contains("golem")) {
            return HealthBarCategory.GOLEM;
        } else if (entity instanceof Enemy) {
            return HealthBarCategory.MONSTER;
        } else if (path.contains("villager") || path.contains("trader")) {
            return HealthBarCategory.VILLAGER;
        } else {
            return entity instanceof Animal ? HealthBarCategory.ANIMAL : null;
        }
    }
}
