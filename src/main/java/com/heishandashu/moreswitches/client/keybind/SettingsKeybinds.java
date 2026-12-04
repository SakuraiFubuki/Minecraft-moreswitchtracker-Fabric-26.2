package com.heishandashu.moreswitches.client.keybind;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.client.ClientTickHook;
import com.heishandashu.moreswitches.client.ui.SettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

public final class SettingsKeybinds {
    public static final Category CATEGORY = Category.register(Identifier.fromNamespaceAndPath("moreswitchtracker", "main"));

    /**
     * 默认键：J。
     *
     * <p>26.3 的原版本这里写的是魔数 {@code 13}——那是 <b>SDL 扫描码</b>里的 J（SDL_SCANCODE_A=4、…、J=13）。
     * 26.2 仍是 GLFW，键码走 {@code InputConstants}（KEY_A=65 … <b>KEY_J=74</b>），
     * 所以 13 在 26.2 上是「未知键」，J 按了不会有反应。这里改用语义常量，避免再被魔数坑。
     *
     * <p>注意：{@code new KeyMapping(...)} 本身是安全的——它只做 {@code Type.getOrCreate(value)}（纯查表）。
     * 真正碰 GLFW 的是显示名，见下面的 {@link #logBoundKeyOnce()} 说明。
     */
    public static final KeyMapping OPEN_SETTINGS = KeyMappingHelper.registerKeyMapping(
        new KeyMapping("key.moreswitchtracker.open_settings", InputConstants.KEY_J, CATEGORY)
    );

    private SettingsKeybinds() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
            while (OPEN_SETTINGS.consumeClick()) {
                Screen current = client.gui.screen();
                if (current instanceof SettingsScreen) {
                    client.gui.setScreen(null);
                } else if (current == null) {
                    client.gui.setScreen(new SettingsScreen(null));
                }
            }
        });
        logBoundKeyOnce();
    }

    /**
     * 在第一帧打印实际生效的绑定键。
     *
     * <p><b>为什么不能在入口点直接打印：</b>Fabric 的客户端入口点在 {@code Minecraft} 构造器里、
     * {@code RenderSystem.initBackendSystem()} 之前执行，此时 GLFW 尚未 {@code glfwInit()}。
     * 而 26.2 的 {@code KeyMapping.getTranslatedKeyMessage()} → {@code InputConstants.Key.getDisplayName()}
     * 会走到 {@code InputConstants.Type.KEYSYM} 的显示名函数：
     *
     * <pre>{@code
     * KEYSYM("key.keyboard", (value, name) -> {
     *     String systemName = GLFW.glfwGetKeyName(value, -1);   // 需要 GLFW 已初始化
     *     return systemName != null ? Component.literal(systemName.toUpperCase(Locale.ROOT))
     *                               : Component.translatable(name);
     * });
     * }</pre>
     *
     * <p>在 {@code glfwInit()} 之前调用 GLFW，会在 GLFW 内部留下一个 {@code GLFW_NOT_INITIALIZED(0x10001)}
     * 挂起错误；紧接着 MC 的 {@code GLX._initGlfw()} 装好错误回调后就会读到它，直接抛
     * {@code IllegalStateException: GLFW error before init: [0x10001] The GLFW library is not initialized}
     * ——表现为「一加载就崩，且与显卡/系统无关」。因此这里推迟到首个 END_CLIENT_TICK，
     * 那时窗口与 GLFW 都已就绪。
     */
    private static void logBoundKeyOnce() {
        ClientTickHook.onEndTick(
            new Consumer<Minecraft>() {
                private boolean logged;

                @Override
                public void accept(Minecraft client) {
                    if (this.logged) {
                        return;
                    }

                    this.logged = true;
                    MoreSwitchesMod.LOGGER
                        .info(
                            "[{}] settings key bound to {} (default J)",
                            new Object[]{"moreswitchtracker", OPEN_SETTINGS.isUnbound() ? "unbound" : OPEN_SETTINGS.getTranslatedKeyMessage().getString()}
                        );
                }
            }
        );
    }

    public static String keyLabel() {
        return OPEN_SETTINGS.isUnbound() ? "?" : OPEN_SETTINGS.getTranslatedKeyMessage().getString();
    }
}
