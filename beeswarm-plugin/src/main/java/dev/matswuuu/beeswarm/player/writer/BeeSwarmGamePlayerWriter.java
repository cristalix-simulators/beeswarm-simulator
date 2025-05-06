package dev.matswuuu.beeswarm.player.writer;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class BeeSwarmGamePlayerWriter implements ByteBufWriter<User> {

    @Override
    public void write(ByteBufWriteContext context, User source, AdvancedByteBuf byteBuf) {
        byteBuf.writeUUID(source.getId());
        byteBuf.writeLong(source.getVipUntil());
    }

}
