package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The world-reading half of {@link BeeEntityController#isPollen}, and above all the unloaded-chunk
 * case.
 *
 * <p>The important assertion here is not {@code assertFalse} — it is
 * {@link #anUnloadedChunkIsNeverReadForABlockId()}'s {@code verify(block, never()).getTypeId()}.
 * A {@code false} on its own would also be produced by an implementation that caught the
 * {@code NullPointerException} {@code CraftBlock.getTypeId()} throws for a chunk-less block, which
 * is a per-block exception on a hot path rather than a guard. The verification is what distinguishes
 * the two.
 */
class PollenBlocksTest {

    private static Block loadedBlock(int typeId) {
        Block block = mock(Block.class);
        when(block.getChunk()).thenReturn(mock(Chunk.class));
        when(block.getTypeId()).thenReturn(typeId);
        return block;
    }

    @Test
    void bothPollenIdsArePollen() {
        // 38 is Material.RED_ROSE; 3154 is the Cristalix torchflower, which has no Material at all.
        // Reading the second one as a Material would answer null and never match.
        assertTrue(PollenBlocks.isPollen(loadedBlock(38)));
        assertTrue(PollenBlocks.isPollen(loadedBlock(3154)));
    }

    @Test
    void anUnloadedChunkIsNotPollen() {
        // An unstubbed Block mock returns null from getChunk(), which is exactly the state
        // CraftBlock is in for a chunk that was never loaded: its chunk field is null.
        assertFalse(PollenBlocks.isPollen(mock(Block.class)));
    }

    @Test
    void anUnloadedChunkIsNeverReadForABlockId() {
        Block block = mock(Block.class);
        when(block.getChunk()).thenReturn(null);

        assertFalse(PollenBlocks.isPollen(block));

        // CraftBlock.getTypeId() is chunk.getHandle().getBlockData(pos).getBlock() with no null
        // check, so calling it here would throw. Not calling it is the whole point of the guard.
        verify(block, never()).getTypeId();
    }

    @Test
    void theMonolithsUnloadedAnswerIsStillNotPollen() {
        // The monolith asked the chunk provider first and returned -1 rather than reading the
        // block. -1 is not a pollen id, so the two spellings of "unloaded" agree.
        assertFalse(BeeEntityController.isPollenBlock(-1));
        assertFalse(PollenBlocks.isPollen(loadedBlock(-1)));
    }

    @Test
    void aNullBlockIsNotPollen() {
        assertFalse(PollenBlocks.isPollen(null));
    }

    @Test
    void anOrdinaryBlockIsNotPollen() {
        assertFalse(PollenBlocks.isPollen(loadedBlock(Material.STONE.getId())));
    }

}
