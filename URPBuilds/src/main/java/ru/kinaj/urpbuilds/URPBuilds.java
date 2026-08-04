package ru.kinaj.urpbuilds;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ru.kinaj.urpbuilds.command.URPBuildsCommand;
import ru.kinaj.urpbuilds.world.UndoHistory;

/**
 * URPBuilds by Kinaj: describe a structure in words and the mod builds it where you stand.
 */
public class URPBuilds implements ModInitializer {
	public static final String MOD_ID = "urpbuilds";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				URPBuildsCommand.register(dispatcher));

		// Undo history is per session only, so it must not leak between worlds.
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> UndoHistory.clearAll());

		LOGGER.info("URPBuilds готов: /urpbuild");
	}
}
