package dev.matswuuu.beeswarm.ant.listener;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.xdark.clientapi.block.Blocks;
import dev.xdark.clientapi.event.block.BlockRightClick;
import dev.xdark.clientapi.util.ActionResult;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class BlockRightClickAntFireEventListener implements EventListener<BlockRightClick> {

    @Override
    public Class<BlockRightClick> getEventClass() {
        return BlockRightClick.class;
    }

    @Override
    public void onEvent(BlockRightClick event) {
        val position = event.getPosition();
        val x = position.getX();
        val y = position.getY() + 1;
        val z = position.getZ();
        val block = Enginex.getWorld().getBlockState(x, y, z);

        if (block.getBlock().getId() == Blocks.FIRE.getId()) {
            event.setResult(ActionResult.FAIL);
        }
    }

}
