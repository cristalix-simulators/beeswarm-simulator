package dev.matswuuu.beeswarm.bytebuf.handlers.mob;

import dev.matswuuu.beeswarm.mob.enemy.ant.Ant;
import dev.matswuuu.beeswarm.mob.enemy.area.AreaMob;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class AntMobWriter implements ByteBufWriter<Ant> {

    @Override
    public void write(ByteBufWriteContext context, Ant source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeUUID(source.getUuid())
                .writeFloat(source.getWidth())
                .writeFloat(source.getHeight())
                .writeItem(source.getTexture())
                .writeDouble(source.getScale())
                .writeInt(source.getEntity().id);
    }

}
