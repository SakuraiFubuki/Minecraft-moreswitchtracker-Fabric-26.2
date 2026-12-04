package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.mojang.blaze3d.platform.Window;
import java.nio.IntBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;

/**
 * 固定游戏窗口尺寸（锁定后不可拖拽缩放，位置仍可移动）。
 *
 * <p>26.3 把窗口层从 GLFW 迁到了 SDL，所以 26.3 版这里调的是 {@code SDLVideo.*}。
 * 26.2 仍是 GLFW（已对本机 26.2 客户端的 {@code Window} 反编译核对），因此这里改用
 * {@code org.lwjgl.glfw.GLFW} 的等价调用：
 * <ul>
 *   <li>{@code SDL_GetWindowSize} → {@code glfwGetWindowSize}</li>
 *   <li>{@code SDL_SetWindowResizable} → {@code glfwSetWindowAttrib(..., GLFW_RESIZABLE, ...)}</li>
 *   <li>{@code SDL_SetWindowMinimum/MaximumSize} → {@code glfwSetWindowSizeLimits}</li>
 *   <li>SDL 的“无上限”是 0；GLFW 对应的是 {@code GLFW_DONT_CARE}(-1)</li>
 * </ul>
 * GLFW 没有读取 size limits 的接口，因此 {@link #isStillApplied()} 改为校验
 * “不可缩放 + 尺寸未变”，与原意等价。
 */
final class GameWindowLock {
    private static final int VANILLA_MIN_WIDTH = 320;
    private static final int VANILLA_MIN_HEIGHT = 240;
    private static final int NO_LIMIT = GLFW.GLFW_DONT_CARE;
    private boolean locked;
    private long windowHandle;
    private int lockedWidth;
    private int lockedHeight;

    boolean isLocked() {
        return this.locked;
    }

    boolean apply(Window window) {
        if (this.locked) {
            return true;
        } else {
            long handle = window.handle();
            if (handle == 0L) {
                MoreSwitchesMod.LOGGER.warn("[{}] window lock: the window has no native handle yet -- not locking", "moreswitchtracker");
                return false;
            } else {
                IntBuffer width = BufferUtils.createIntBuffer(1);
                IntBuffer height = BufferUtils.createIntBuffer(1);
                GLFW.glfwGetWindowSize(handle, width, height);
                this.lockedWidth = width.get(0);
                this.lockedHeight = height.get(0);
                if (this.lockedWidth > 0 && this.lockedHeight > 0) {
                    this.windowHandle = handle;
                    this.pin(handle);
                    this.locked = true;
                    MoreSwitchesMod.LOGGER
                        .info(
                            "[{}] window lock on: size fixed at {}x{}, position left free",
                            new Object[]{"moreswitchtracker", this.lockedWidth, this.lockedHeight}
                        );
                    return true;
                } else {
                    MoreSwitchesMod.LOGGER
                        .warn("[{}] window lock: read an invalid window size {}x{}", new Object[]{"moreswitchtracker", this.lockedWidth, this.lockedHeight});
                    return false;
                }
            }
        }
    }

    private void pin(long handle) {
        GLFW.glfwSetWindowAttrib(handle, GLFW.GLFW_RESIZABLE, GLFW.GLFW_FALSE);
        GLFW.glfwSetWindowSizeLimits(handle, this.lockedWidth, this.lockedHeight, this.lockedWidth, this.lockedHeight);
    }

    boolean isStillApplied() {
        if (this.locked && this.windowHandle != 0L) {
            long handle = this.windowHandle;
            if (GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_RESIZABLE) != GLFW.GLFW_FALSE) {
                return false;
            } else {
                IntBuffer width = BufferUtils.createIntBuffer(1);
                IntBuffer height = BufferUtils.createIntBuffer(1);
                GLFW.glfwGetWindowSize(handle, width, height);
                return width.get(0) == this.lockedWidth && height.get(0) == this.lockedHeight;
            }
        } else {
            return false;
        }
    }

    void reapply() {
        if (this.locked && this.windowHandle != 0L) {
            this.pin(this.windowHandle);
        }
    }

    void release() {
        if (this.locked) {
            long handle = this.windowHandle;
            this.locked = false;
            GLFW.glfwSetWindowAttrib(handle, GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE);
            GLFW.glfwSetWindowSizeLimits(handle, VANILLA_MIN_WIDTH, VANILLA_MIN_HEIGHT, NO_LIMIT, NO_LIMIT);
            MoreSwitchesMod.LOGGER.info("[{}] window lock off", "moreswitchtracker");
        }
    }
}
