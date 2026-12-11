package de.cleanview;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class CleanView implements ClientModInitializer {
    private static boolean wasDown = false;
    private static int ticks = 0;

    @Override
    public void onInitializeClient() {
        Config.load();
    }

    /** Wird jeden Client-Tick aufgerufen (per Mixin). */
    public static void onTick(Minecraft mc) {
        long window = GLFW.glfwGetCurrentContext();
        boolean down = window != 0L && GLFW.glfwGetKey(window, GLFW.GLFW_KEY_M) == GLFW.GLFW_PRESS;
        if (down && !wasDown && mc.screen == null && mc.level != null) {
            mc.setScreen(new CleanViewScreen());
        }
        wasDown = down;

        if (mc.options != null && ++ticks % 20 == 0) {
            Config.applyOptions(mc.options, false);
        }
    }
}
