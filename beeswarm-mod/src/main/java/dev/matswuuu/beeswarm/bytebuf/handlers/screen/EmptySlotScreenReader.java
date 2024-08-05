package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.screen.slot.BeeRarity;
import dev.matswuuu.beeswarm.screen.slot.EmptySlotScreen;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class EmptySlotScreenReader implements ByteBufReader<EmptySlotScreen> {

    @Override
    public Class<?> getType() {
        return EmptySlotScreen.class;
    }

    @Override
    public EmptySlotScreen read(ByteBufReadContext context, AdvancedByteBuf source) {
        val index = source.readInt();
        val item = source.readItem();
        return new EmptySlotScreen(index, item, BeeRarity.NONE);
    }

}
