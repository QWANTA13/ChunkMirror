package ru.chunkmirror;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * When a block is placed or broken, apply the same BlockState
 * at the same LOCAL chunk coordinates in every other loaded chunk.
 *
 * Block entities (chest contents, etc.) are NOT copied — only the block type/state.
 * Recursion is blocked with a ThreadLocal flag.
 */
public class MirrorEvents {

    /** True while we are applying mirrored changes — ignore nested events. */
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
        // After break the block becomes air — mirror air at that local pos
        mirror(level, event.getPos(),
                net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
    }

    /**
     * Copy {@code state} to the same local (x,y,z inside chunk) in all other loaded chunks.
     */
    private void mirror(ServerLevel level, BlockPos origin, BlockState state) {
        ChunkPos originChunk = new ChunkPos(origin);
        int localX = origin.getX() & 15;
        int localZ = origin.getZ() & 15;
        int y = origin.getY();

        if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
            return;
        }

        MIRRORING.set(true);
        try {
            // Forge/vanilla: iterate loaded chunks
            level.getChunkSource().chunkMap.getChunks().forEach(holder -> {
                LevelChunk chunk = holder.getFullChunk();
                if (chunk == null) {
                    return;
                }
                ChunkPos cp = chunk.getPos();
                // skip the chunk where the original change happened
                if (cp.equals(originChunk)) {
                    return;
                }
                BlockPos target = new BlockPos(
                        (cp.x << 4) + localX,
                        y,
                        (cp.z << 4) + localZ
                );
                // flags: 2 = notify clients, 16 = no neighbor updates flood (lighter)
                // 2 | 16 = 18
                level.setBlock(target, state, 18);
            });
        } finally {
            MIRRORING.set(false);
        }
    }
}
