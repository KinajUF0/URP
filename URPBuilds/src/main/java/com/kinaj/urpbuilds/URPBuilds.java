package com.kinaj.urpbuilds;

import com.kinaj.urpbuilds.build.BuildManager;
import com.kinaj.urpbuilds.command.BuildCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * URPBuilds by Kinaj — type what you want ("особняк", "замок", "маяк"...) and watch it rise,
 * block by block, right in front of you.
 */
public final class URPBuilds implements ModInitializer {

	public static final String MOD_ID = "urpbuilds";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("URPBuilds загружен — используй /urpbuild <запрос>, например /urpbuild особняк");

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> BuildCommand.register(dispatcher));
		ServerTickEvents.END_SERVER_TICK.register(BuildManager.INSTANCE::onServerTick);
	}
}
