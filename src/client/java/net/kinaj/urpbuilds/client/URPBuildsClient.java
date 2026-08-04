package net.kinaj.urpbuilds.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.kinaj.urpbuilds.client.screen.BuildRequestScreen;
import net.kinaj.urpbuilds.network.BuildRequestPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class URPBuildsClient implements ClientModInitializer {
	public static final KeyMapping OPEN_BUILD_GUI = new KeyMapping(
			"key.urpbuilds.open_gui",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_B,
			KeyMapping.Category.MISC
	);

	@Override
	public void onInitializeClient() {
		KeyBindingHelper.registerKeyBinding(OPEN_BUILD_GUI);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_BUILD_GUI.consumeClick()) {
				openBuildScreen(client);
			}
		});
	}

	public static void openBuildScreen(Minecraft client) {
		if (client.player != null) {
			client.setScreen(new BuildRequestScreen());
		}
	}

	public static void sendBuildRequest(String request) {
		ClientPlayNetworking.send(new BuildRequestPayload(request));
	}
}
