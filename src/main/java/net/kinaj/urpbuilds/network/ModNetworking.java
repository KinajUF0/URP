package net.kinaj.urpbuilds.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kinaj.urpbuilds.build.BuildService;
import net.kinaj.urpbuilds.build.SmartBuildResolver;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

public final class ModNetworking {
	private static final int MAX_REQUEST_LENGTH = 64;

	private ModNetworking() {
	}

	public static void registerPayloads() {
		PayloadTypeRegistry.playC2S().register(BuildRequestPayload.TYPE, BuildRequestPayload.CODEC);
	}

	public static void registerServerReceiver() {
		ServerPlayNetworking.registerGlobalReceiver(BuildRequestPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> handleBuildRequest(player, payload.request()));
		});
	}

	private static void handleBuildRequest(ServerPlayer player, String request) {
		if (!player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
			player.sendSystemMessage(Component.translatable("command.urpbuilds.no_permission"));
			return;
		}

		String trimmed = request == null ? "" : request.trim();
		if (trimmed.isEmpty()) {
			player.sendSystemMessage(Component.translatable("command.urpbuilds.empty_request"));
			return;
		}

		if (trimmed.length() > MAX_REQUEST_LENGTH) {
			player.sendSystemMessage(Component.translatable("command.urpbuilds.too_long", MAX_REQUEST_LENGTH));
			return;
		}

		var blueprint = SmartBuildResolver.resolve(trimmed);
		BuildService.buildForPlayer(player, trimmed);
		player.sendSystemMessage(Component.translatable("command.urpbuilds.success", blueprint.displayName()));
	}
}
