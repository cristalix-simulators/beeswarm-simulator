package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import org.bukkit.Chunk;
import org.bukkit.block.Block;

/**
 * Whether a world block is a pollen block — the world-reading half of
 * {@link BeeEntityController#isPollen(java.util.UUID, int, int, int)}.
 *
 * <h2>Why the chunk guard is not optional</h2>
 *
 * <p>The monolith asked its chunk provider first and answered {@code -1} for a chunk that was not
 * loaded. {@code -1} is not in {@code POLLEN_ID}, so the answer was "not pollen", and the bee
 * chain moved on. Nothing ever read a block out of an unloaded chunk.
 *
 * <p>On this platform that guard is not a courtesy, it is the difference between an answer and a
 * crash. {@code CraftBlock.getTypeId()} compiles down to
 * {@code chunk.getHandle().getBlockData(pos).getBlock()} with no null check, so a block whose chunk
 * field is null throws {@code NullPointerException} — verified with {@code javap -c} on the
 * resolved {@code gg.cristalix:diamondpaper:1.4.16}. {@code CraftBlock.getChunk()} is the plain
 * field read, so it answers null without throwing and the guard is safe to make first.
 *
 * <p>So {@link #isPollen(Block)} returns {@code false} for an unloaded chunk, which is the
 * monolith's {@code -1} by another route, and never calls {@code getTypeId()} there.
 * {@code PollenBlocksTest} mocks a chunk-less {@link Block} and pins it.
 *
 * <h2>What is not here</h2>
 *
 * <p>{@code isPollen} itself, and the {@code ServerBeeEntityController} that implements it. That
 * controller is the bee tick loop: it needs the {@code PlayerContext} thread local the monolith
 * kept per player, a {@code GamePlayerService} to enumerate bees, and a decision about which thread
 * the loop runs on. All of that is the next task's, and a half-built controller here would be a
 * class with a working {@code isPollen} and a {@code move()} that never fires — worse than none.
 * This class is the one line that controller needs:
 *
 * <pre>{@code
 * @Override
 * public boolean isPollen(UUID playerId, int x, int y, int z) {
 *     Player player = Bukkit.getPlayer(playerId);
 *     return player != null && PollenBlocks.isPollen(player.getWorld().getBlockAt(x, y, z));
 * }
 * }</pre>
 */
public final class PollenBlocks {

    private PollenBlocks() {
    }

    /**
     * Whether {@code block} is one of {@link BeeEntityController#POLLEN_ID}. {@code false} for a
     * null block, and for a block in an unloaded chunk.
     *
     * <p>Suppressed because {@code Block.getTypeId()} is deprecated and the deprecation is the
     * point: it is the only identifier that answers for the torchflower, which has no
     * {@code Material}. See {@link BeeEntityController#isPollenBlock(int)}.
     */
    @SuppressWarnings("deprecation")
    public static boolean isPollen(Block block) {
        if (block == null) {
            return false;
        }
        Chunk chunk = block.getChunk();
        if (chunk == null) {
            return false;
        }
        return BeeEntityController.isPollenBlock(block.getTypeId());
    }

}
