package dev.matswuuu.beeswarm.bytebuf.handlers.menu;

import dev.matswuuu.beeswarm.hive.slot.screen.BeeRarity;
import dev.matswuuu.beeswarm.hive.slot.screen.EmptySlotScreen;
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
