package com.heishandashu.moreswitches.client.healthbar;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.config.HealthBarCategory;
import com.heishandashu.moreswitches.config.HealthBarDisplay;
import com.heishandashu.moreswitches.config.ModSettings;
import com.heishandashu.tracker.client.diagnostic.RenderWatchdog;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class HealthBarOverlay {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("moreswitchtracker", "health_bar");
    private static final float WORLD_BAR_WIDTH = 1.35F;
    private static final float BAR_ASPECT = 0.11F;
    private static final float TEXT_ASPECT = 0.16F;
    private static final float MIN_BAR_WIDTH = 10.0F;
    private static final float MAX_BAR_WIDTH = 200.0F;
    private static final float MIN_BAR_HEIGHT = 3.0F;
    private static final float MAX_BAR_HEIGHT = 22.0F;
    private static final float MIN_TEXT_SCALE = 0.5F;
    private static final float MAX_TEXT_SCALE = 2.0F;
    private static final double RANGE = 48.0;
    private static final int MAX_BARS = 48;
    private static final double HEAD_GAP = 0.42;
    private static final int BORDER_COLOR = -15924220;
    private static final int TRACK_COLOR = -14020078;
    private static final int FILL_TOP_COLOR = -50373;
    private static final int FILL_BOTTOM_COLOR = -7602176;
    private static final int GLOSS_COLOR = 1442840575;
    private static final int TEXT_COLOR = -1;
    private static boolean warned;
    private static boolean reported;

    private HealthBarOverlay() {
    }

    public static void register() {
        HudElementRegistry.addLast(HUD_ID, HealthBarOverlay::render);
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        RenderWatchdog.beat();
        ModSettings settings = ModSettings.get();
        HealthBarDisplay display = settings.healthBarDisplay();
        if (display != HealthBarDisplay.OFF) {
            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel level = minecraft.level;
            LocalPlayer self = minecraft.player;
            if (level != null && self != null) {
                try {
                    draw(graphics, minecraft, level, self, settings, display, delta.getGameTimeDeltaPartialTick(false));
                } catch (Throwable var8) {
                    if (!warned) {
                        warned = true;
                        MoreSwitchesMod.LOGGER.warn("[{}] health bar overlay could not draw", "moreswitchtracker", var8);
                    }
                }
            }
        }
    }

    private static void draw(
        GuiGraphicsExtractor graphics,
        Minecraft minecraft,
        ClientLevel level,
        LocalPlayer self,
        ModSettings settings,
        HealthBarDisplay display,
        float partialTick
    ) {
        List<LivingEntity> targets = collect(level, self, settings, partialTick);
        if (!reported) {
            reported = true;
            MoreSwitchesMod.LOGGER
                .info(
                    "[{}] health bar: {} creatures in range, display={}, size={}",
                    new Object[]{"moreswitchtracker", targets.size(), display.id(), settings.healthBarSize().id()}
                );
        }

        if (!targets.isEmpty()) {
            int width = minecraft.getWindow().getGuiScaledWidth();
            int height = minecraft.getWindow().getGuiScaledHeight();
            Camera camera = minecraft.gameRenderer.mainCamera();
            Vec3 eye = camera.position();
            Matrix4f viewProjection = camera.getViewRotationProjectionMatrix(new Matrix4f());
            Font font = minecraft.font;
            float sizeFactor = settings.healthBarSize().factor();
            float worldWidth = 1.35F * sizeFactor;
            double tanHalfFov = Math.tan(Math.toRadians(camera.getFov()) / 2.0);
            float[] screen = new float[2];

            for (LivingEntity entity : targets) {
                Vec3 anchor = anchorOf(entity, partialTick);
                double distance = eye.distanceTo(anchor);
                if (!(distance > 48.0) && project(viewProjection, eye, anchor, width, height, screen)) {
                    double pixelsPerBlock = height / 2.0 / (tanHalfFov * Math.max(0.25, distance));
                    float barWidth = clamp((float)(worldWidth * pixelsPerBlock), 10.0F, 200.0F);
                    float barHeight = clamp(barWidth * 0.11F, 3.0F, 22.0F);
                    float textScale = clamp((float)(worldWidth * 0.16F * pixelsPerBlock / Math.max(1, 9)), 0.5F, 2.0F);
                    float exactX = screen[0];
                    float exactY = screen[1];
                    int baseX = (int)Math.floor(exactX);
                    int baseY = (int)Math.floor(exactY);
                    Matrix3x2fStack pose = graphics.pose();
                    pose.pushMatrix();
                    pose.translate(exactX - baseX, exactY - baseY);
                    int barPixels = Math.round(barWidth);
                    int barPixelsHigh = Math.round(barHeight);
                    if (display.showsBar()) {
                        drawBar(graphics, entity, baseX, baseY, barPixels, barPixelsHigh);
                    }

                    if (display.showsNumbers()) {
                        int textTop = display.showsBar()
                            ? baseY - barPixelsHigh / 2 - Math.round(9.0F * textScale) - 1
                            : baseY - Math.round(9.0F * textScale) / 2;
                        drawNumbers(graphics, font, entity, baseX, textTop, textScale);
                    }

                    pose.popMatrix();
                }
            }
        }
    }

    private static Vec3 anchorOf(LivingEntity entity, float partialTick) {
        return new Vec3(
            Mth.lerp(partialTick, entity.xo, entity.getX()),
            Mth.lerp(partialTick, entity.yo, entity.getY()) + entity.getBbHeight() + 0.42,
            Mth.lerp(partialTick, entity.zo, entity.getZ())
        );
    }

    private static boolean project(Matrix4f viewProjection, Vec3 eye, Vec3 point, int width, int height, float[] out) {
        Vector4f clip = viewProjection.transform(new Vector4f((float)(point.x - eye.x), (float)(point.y - eye.y), (float)(point.z - eye.z), 1.0F));
        if (clip.w <= 1.0E-4F) {
            return false;
        } else {
            float ndcX = clip.x / clip.w;
            float ndcY = clip.y / clip.w;
            if (!(Math.abs(ndcX) > 1.0F) && !(Math.abs(ndcY) > 1.0F)) {
                out[0] = (ndcX * 0.5F + 0.5F) * width;
                out[1] = (0.5F - ndcY * 0.5F) * height;
                return true;
            } else {
                return false;
            }
        }
    }

    private static void drawBar(GuiGraphicsExtractor graphics, LivingEntity entity, int centerX, int centerY, int barWidth, int barHeight) {
        int left = centerX - barWidth / 2;
        int top = centerY - barHeight / 2;
        int right = left + barWidth;
        int bottom = top + barHeight;
        float max = Math.max(1.0F, entity.getMaxHealth());
        float ratio = Math.max(0.0F, Math.min(1.0F, entity.getHealth() / max));
        int filled = Math.round(barWidth * ratio);
        graphics.fill(left - 1, top - 1, right + 1, bottom + 1, -15924220);
        graphics.fill(left, top, right, bottom, -14020078);
        if (filled > 0) {
            graphics.fillGradient(left, top, left + filled, bottom, -50373, -7602176);
            if (barHeight >= 4) {
                graphics.fill(left, top, left + filled, top + 1, 1442840575);
            }
        }
    }

    private static void drawNumbers(GuiGraphicsExtractor graphics, Font font, LivingEntity entity, int centerX, int textTop, float scale) {
        String label = formatHealth(entity.getHealth()) + "/" + formatHealth(entity.getMaxHealth());
        float scaledWidth = font.width(label) * scale;
        float x = centerX - scaledWidth / 2.0F;
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x, textTop);
        pose.scale(scale, scale);
        graphics.text(font, label, 0, 0, -1, true);
        pose.popMatrix();
    }

    private static String formatHealth(float value) {
        float rounded = Math.round(value);
        return Math.abs(value - rounded) < 0.05F ? Integer.toString((int)rounded) : String.format(Locale.ROOT, "%.1f", value);
    }

    private static List<LivingEntity> collect(ClientLevel level, LocalPlayer self, ModSettings settings, float partialTick) {
        Vec3 eye = Minecraft.getInstance().gameRenderer.mainCamera().position();
        List<LivingEntity> found = new ArrayList<>();

        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof LivingEntity living && living != self && living.isAlive() && !living.isInvisible()) {
                HealthBarCategory category = HealthBarCategoryResolver.of(living);
                if (category != null && settings.isHealthBarEnabled(category) && !(eye.distanceToSqr(anchorOf(living, partialTick)) > 2304.0)) {
                    found.add(living);
                }
            }
        }

        if (found.size() > 48) {
            found.sort(Comparator.comparingDouble(entityx -> eye.distanceToSqr(anchorOf(entityx, partialTick))));
            return new ArrayList<>(found.subList(0, 48));
        } else {
            return found;
        }
    }

    private static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }
}
