package dev.matswuuu.beeswarm.bytebuf.handlers.hud;

import dev.matswuuu.beeswarm.hud.effects.EffectElement;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class EffectElementReader implements ByteBufReader<EffectElement> {

    @Override
    public Class<?> getType() {
        return EffectElement.class;
    }
    
    @Override
    public EffectElement read(ByteBufReadContext context, AdvancedByteBuf source) {
        val name = source.readString();
        val texture = source.readString();
        val amount = source.readInt();
        val start = source.readLong();
        val end = source.readLong();
        return new EffectElement(name, texture, amount, start, end);
    }
    
}
