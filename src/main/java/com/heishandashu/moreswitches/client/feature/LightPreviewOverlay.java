package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.client.light.ClientHeldLight;
import com.heishandashu.moreswitches.light.LightFalloff;
import com.heishandashu.moreswitches.light.LightPreviewRule;
import com.heishandashu.moreswitches.light.ScreenProjection;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

public final class LightPreviewOverlay implements ClientFeature {
    private static final int CYAN = -16718363;
    private static final int MAX_NUMBERS = 320;
    private boolean active;
    private static boolean hudRegistered;

    @Override
    public void register(String switchId) {
        this.active = this.enabled(switchId);
        MoreSwitchesMod.LOGGER.info("[{}] switch '{}' starts {}", new Object[]{"moreswitchtracker", "light_preview", this.active ? "on" : "off"});
        if (!hudRegistered) {
            hudRegistered = true;
            HudElementRegistry.addLast(MoreSwitchesMod.id("light_preview"), this::renderHud);
        }
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (this.active != enabled) {
            this.active = enabled;
            MoreSwitchesMod.LOGGER.info("[{}] switch '{}' -> {}", new Object[]{"moreswitchtracker", "light_preview", enabled});
        }
    }

    public void renderHud(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (this.active && LightPreviewRule.previewEnabled()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null && minecraft.player != null) {
                int emission = ClientHeldLight.emission(minecraft);
                if (emission > 0) {
                    Vec3 centre = ClientHeldLight.centre(minecraft);
                    if (centre != null) {
                        float partialTick = delta.getGameTimeDeltaPartialTick(false);
                        Vec3 eye = minecraft.player.getEyePosition(partialTick);
                        Vec3 look = minecraft.player.getViewVector(partialTick);
                        double fov = ((Integer)minecraft.options.fov().get()).intValue();
                        int width = graphics.guiWidth();
                        int height = graphics.guiHeight();

                        for (LightPreviewOverlay.Entry entry : collect(minecraft, centre, emission, eye, look, fov, width, height)) {
                            String text = Integer.toString(entry.level());
                            int textWidth = minecraft.font.width(text);
                            graphics.text(
                                minecraft.font, text, (int)Math.round(entry.point().x()) - textWidth / 2, (int)Math.round(entry.point().y()), -16718363
                            );
                        }
                    }
                }
            }
        }
    }

    private static List<LightPreviewOverlay.Entry> collect(
        Minecraft minecraft, Vec3 centre, int emission, Vec3 eye, Vec3 look, double fov, int width, int height
    ) {
        int reach = LightFalloff.reach(emission);
        BlockPos origin = BlockPos.containing(centre);
        List<LightPreviewOverlay.Entry> entries = new ArrayList<>();

        for (int dx = -reach; dx <= reach; dx++) {
            for (int dy = -reach; dy <= reach; dy++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (isLabelled(minecraft, pos)) {
                        int simulated = ClientHeldLight.levelAt(minecraft, pos, emission, centre);
                        if (simulated > 0 && minecraft.level.getBrightness(LightLayer.BLOCK, pos) < simulated) {
                            ScreenProjection.Point point = ScreenProjection.project(
                                eye.x, eye.y, eye.z, look.x, look.y, look.z, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, fov, width, height
                            );
                            if (ScreenProjection.onScreen(point, width, height, 24)) {
                                entries.add(new LightPreviewOverlay.Entry(point, simulated, eye.distanceToSqr(Vec3.atCenterOf(pos))));
                            }
                        }
                    }
                }
            }
        }

        entries.sort(Comparator.comparingDouble(LightPreviewOverlay.Entry::distanceSqr));
        return entries.size() > 320 ? entries.subList(0, 320) : entries;
    }

    private static boolean isLabelled(Minecraft minecraft, BlockPos pos) {
        return minecraft.level.isLoaded(pos) && !minecraft.level.getBlockState(pos).isAir() && minecraft.level.getBlockState(pos.above()).isAir();
    }

    private record Entry(ScreenProjection.Point point, int level, double distanceSqr) {
    }
}
