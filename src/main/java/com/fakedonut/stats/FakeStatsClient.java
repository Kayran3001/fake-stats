package com.fakedonut.stats;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public class FakeStatsClient implements ClientModInitializer {
    private boolean wasDown = false;

    @Override
    public void onInitializeClient() {
        FakeData.load();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_COMMA) == GLFW.GLFW_PRESS;
            if (down && !wasDown && client.currentScreen == null) {
                client.setScreen(new FakeStatsScreen());
            }
            wasDown = down;
        });
    }
}
