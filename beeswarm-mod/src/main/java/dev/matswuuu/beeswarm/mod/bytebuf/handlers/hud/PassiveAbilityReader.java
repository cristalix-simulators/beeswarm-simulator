package dev.matswuuu.beeswarm.mod.bytebuf.handlers.hud;

import dev.matswuuu.beeswarm.mod.hud.passiveabilities.PassiveAbility;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

public class PassiveAbilityReader implements ByteBufReader<PassiveAbility> {

    @Override
    public Class<?> getType() {
        return PassiveAbility.class;
    }
    
    @Override
    public PassiveAbility read(ByteBufReadContext context, AdvancedByteBuf source) {
        return new PassiveAbility(
                source.readString(),
                source.readInt(),
                source.readString(),
                source.readStringList()
        );
    }
    
}
