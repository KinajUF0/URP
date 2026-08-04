package net.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

public final class BuildService {
	private BuildService() {
	}

	public static void buildForPlayer(ServerPlayer player, String request) {
		BuildBlueprint blueprint = SmartBuildResolver.resolve(request);
		ServerLevel level = player.level();
		Direction facing = player.getDirection();
		BlockPos origin = findBuildOrigin(level, player.blockPosition(), facing, blueprint);

		UniversalStructureGenerator.generate(level, origin, facing, blueprint, request);
	}

	public static BlockPos findBuildOrigin(ServerLevel level, BlockPos playerPos, Direction facing, BuildBlueprint blueprint) {
		int offset = blueprint.footprint() / 2 + 3;
		BlockPos front = playerPos.relative(facing, offset);
		int groundY = level.getHeight(Heightmap.Types.WORLD_SURFACE, front.getX(), front.getZ());
		return new BlockPos(front.getX(), groundY, front.getZ());
	}
}
