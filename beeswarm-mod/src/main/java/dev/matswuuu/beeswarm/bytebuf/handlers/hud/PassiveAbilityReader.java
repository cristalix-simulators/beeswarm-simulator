package dev.matswuuu.beeswarm.bytebuf.handlers.hud;

import dev.matswuuu.beeswarm.hud.passiveabilities.PassiveAbility;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class PassiveAbilityReader implements ByteBufReader<PassiveAbility> {

    @Override
    public Class<?> getType() {
        return PassiveAbility.class;
    }
    
    @Override
    public PassiveAbility read(ByteBufReadContext context, AdvancedByteBuf source) {
        return new PassiveAbility(
                source.readString(),
                source.readString(),
                source.readStringList(),
                source.readItem()
        );
    }
    
}
