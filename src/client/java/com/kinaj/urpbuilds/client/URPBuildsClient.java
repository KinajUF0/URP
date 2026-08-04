package com.kinaj.urpbuilds.client;

import com.kinaj.urpbuilds.URPBuildsMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class URPBuildsClient implements ClientModInitializer {
	private static KeyMapping openRequestKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(URPBuildsMod.id("main"));

		openRequestKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.urpbuilds.open_request",
				GLFW.GLFW_KEY_B,
				category
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openRequestKey.consumeClick()) {
				if (client.player != null) {
					client.setScreen(new BuildRequestScreen());
				}
			}
		});

		URPBuildsMod.LOGGER.info("URPBuilds client ready (key: B)");
	}
}
