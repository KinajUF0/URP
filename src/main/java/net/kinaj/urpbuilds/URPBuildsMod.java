package net.kinaj.urpbuilds;

import net.fabricmc.api.ModInitializer;
import net.kinaj.urpbuilds.command.BuildCommand;
import net.kinaj.urpbuilds.network.ModNetworking;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class URPBuildsMod implements ModInitializer {
	public static final String MOD_ID = "urpbuilds";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModNetworking.registerPayloads();
		ModNetworking.registerServerReceiver();
		BuildCommand.register();
		LOGGER.info("URPBuilds by Kinaj загружен — нажмите B или используйте /urpbuild <запрос>");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
