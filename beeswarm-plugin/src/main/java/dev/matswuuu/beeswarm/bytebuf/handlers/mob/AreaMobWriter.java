package dev.matswuuu.beeswarm.bytebuf.handlers.mob;

import dev.matswuuu.beeswarm.entity.mob.enemy.area.AreaMob;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class AreaMobWriter implements ByteBufWriter<AreaMob> {

    @Override
    public void write(ByteBufWriteContext context, AreaMob source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeUUID(source.getUuid())
                .writeFloat(source.getWidth())
                .writeFloat(source.getHeight())
                .writeItem(source.getTexture())
                .writeDouble(source.getScale())
                .writeString(source.getTextureLocation())
                .writeInt(source.getEntity().id);
    }

}
