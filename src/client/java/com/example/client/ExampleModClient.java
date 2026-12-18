package com.example.client;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ExampleModClient implements ClientModInitializer {
    private static boolean wasDown = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            long window = GLFW.glfwGetCurrentContext();
            boolean down = window != 0L
                && GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !wasDown) {
                if (mc.screen == null) {
                    mc.setScreen(new ClickGui());
                } else if (mc.screen instanceof ClickGui) {
                    mc.setScreen(null);
                }
            }
            wasDown = down;
        });
    }
}
