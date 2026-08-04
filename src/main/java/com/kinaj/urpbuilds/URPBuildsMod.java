package com.kinaj.urpbuilds;

import com.kinaj.urpbuilds.build.BuildScheduler;
import com.kinaj.urpbuilds.catalog.BuildCatalog;
import com.kinaj.urpbuilds.command.BuildCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class URPBuildsMod implements ModInitializer {
	public static final String MOD_ID = "urpbuilds";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		BuildCatalog.bootstrap();
		BuildCommand.register();
		ServerTickEvents.END_SERVER_TICK.register(BuildScheduler::tick);
		LOGGER.info("URPBuilds by Kinaj loaded — {} build templates ready", BuildCatalog.size());
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
