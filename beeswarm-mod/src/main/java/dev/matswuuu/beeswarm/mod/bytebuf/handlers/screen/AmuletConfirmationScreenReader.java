package dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.mod.screen.amulet.AmuletConfirmationScreen;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

public class AmuletConfirmationScreenReader implements ByteBufReader<AmuletConfirmationScreen> {

    @Override
    public Class<?> getType() {
        return AmuletConfirmationScreen.class;
    }

    @Override
    public AmuletConfirmationScreen read(ByteBufReadContext context, AdvancedByteBuf source) {
        return new AmuletConfirmationScreen(
                source.readString(),
                source.readStringList(),
                source.readString(),
                source.readStringList()
        );
    }

}
