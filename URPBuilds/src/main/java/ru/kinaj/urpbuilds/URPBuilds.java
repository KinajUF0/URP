package ru.kinaj.urpbuilds;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class URPBuilds implements ModInitializer {
	public static final String MOD_ID = "urpbuilds";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("URPBuilds loaded");
	}
}
