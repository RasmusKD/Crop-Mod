package com.rasmus.cropmod.client;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * destroyBlock runs inside the prediction window, before the packet even
 * leaves the client, so a count taken there means "the client thought this
 * was legal" - a server that rejects the break (protection plugins) would
 * still be counted. Each break parks here instead until the server has had
 * time to answer. A refusal restores the exact block state and drops the
 * entry; a freshly replanted crop has another age, so the harvest counts.
 */
public final class PendingHarvests {

    private record Pending(BlockPos pos, BlockState state, long deadline) {
    }

    private static final int CONFIRM_TICKS = 4;
    private static final ArrayDeque<Pending> QUEUE = new ArrayDeque<>();

    private PendingHarvests() {
    }

    public static void add(BlockPos pos, BlockState state, long gameTime, int latencyMs) {
        int latencyTicks = Math.clamp(latencyMs, 0, 5000) / 50;
        QUEUE.add(new Pending(pos.immutable(), state, gameTime + CONFIRM_TICKS + latencyTicks));
    }

    public static void tick(Minecraft client) {
        if (QUEUE.isEmpty()) {
            return;
        }
        if (client.level == null) {
            QUEUE.clear();
            return;
        }
        long now = client.level.getGameTime();
        while (!QUEUE.isEmpty() && QUEUE.peek().deadline <= now) {
            Pending pending = QUEUE.poll();
            if (client.level.getBlockState(pending.pos) != pending.state) {
                HarvestStatistics.getInstance().recordHarvest(pending.state.getBlock());
            }
        }
    }

    public static void clear() {
        QUEUE.clear();
    }
}
