package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen;

import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.amulet.element.confirmation.AmuletConfirmationScreen;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

@Component
public class AmuletConfirmationScreenReader implements ByteBufReader<AmuletConfirmationScreen> {

    @Override
    public Class<?> getType() {
        return AmuletConfirmationScreen.class;
    }

    @Override
    public AmuletConfirmationScreen read(ByteBufReadContext context, AdvancedByteBuf source) {
        return new AmuletConfirmationScreen(
                source.readString(),
                context.readCollection(source, Stat.class),
                source.readString(),
                context.readCollection(source, Stat.class)
        );
    }

}
