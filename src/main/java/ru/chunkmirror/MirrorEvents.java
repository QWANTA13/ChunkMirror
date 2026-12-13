package ru.chunkmirror;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashSet;
import java.util.Set;

public class MirrorEvents {

    private static final ThreadLocal<Boolean> MIRRORING =
            ThreadLocal.withInitial(() -> false);

    @SubscribeEvent
    public void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!ChunkMirror.enabled) {
            return;
        }
        if (Boolean.TRUE.equals(MIRRORING.get())) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        mirror(level, event.getPos(), event.getPlacedBlock());
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!ChunkMirror.enabled) {
            return;
        }
        if (Boolean.TRUE.equals(MIRRORING.get())) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        mirror(level, event.getPos(),
                net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
    }

    private void mirror(ServerLevel level, BlockPos origin, BlockState state) {
        ChunkPos originChunk = new ChunkPos(origin);
        int localX = origin.getX() & 15;
        int localZ = origin.getZ() & 15;
        int y = origin.getY();

        if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
            return;
        }

        Set<ChunkPos> targets = collectLoadedChunks(level);
        targets.remove(originChunk);

        MIRRORING.set(true);
        try {
            for (ChunkPos cp : targets) {
                BlockPos target = new BlockPos(
                        (cp.x << 4) + localX,
                        y,
                        (cp.z << 4) + localZ
                );
                level.setBlock(target, state, 18);
            }
        } finally {
            MIRRORING.set(false);
        }
    }

    private static Set<ChunkPos> collectLoadedChunks(ServerLevel level) {
        Set<ChunkPos> set = new HashSet<>();
        int range = level.getServer().getPlayerList().getViewDistance();

        for (ServerPlayer player : level.players()) {
            ChunkPos center = player.chunkPosition();
            for (int dx = -range; dx <= range; dx++) {
                for (int dz = -range; dz <= range; dz++) {
                    int cx = center.x + dx;
                    int cz = center.z + dz;
                    if (level.hasChunk(cx, cz)) {
                        set.add(new ChunkPos(cx, cz));
                    }
                }
            }
        }

        BlockPos spawn = level.getSharedSpawnPos();
        ChunkPos spawnChunk = new ChunkPos(spawn);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int cx = spawnChunk.x + dx;
                int cz = spawnChunk.z + dz;
                if (level.hasChunk(cx, cz)) {
                    set.add(new ChunkPos(cx, cz));
                }
            }
        }

        return set;
    }
}
