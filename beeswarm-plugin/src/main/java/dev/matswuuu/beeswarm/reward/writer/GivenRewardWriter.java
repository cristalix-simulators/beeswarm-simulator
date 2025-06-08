package dev.matswuuu.beeswarm.reward.writer;

import dev.matswuuu.beeswarm.reward.GivenReward;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class GivenRewardWriter implements ByteBufWriter<GivenReward> {

    @Override
    public void write(ByteBufWriteContext context, GivenReward source, AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getName())
                .writeLong((long) source.getAmount());
    }

}
