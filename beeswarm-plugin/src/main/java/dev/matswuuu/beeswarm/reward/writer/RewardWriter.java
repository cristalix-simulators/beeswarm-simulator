package dev.matswuuu.beeswarm.reward.writer;

import dev.matswuuu.beeswarm.reward.GivenReward;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class RewardWriter implements ByteBufWriter<Reward> {

    @Override
    public void write(ByteBufWriteContext context, Reward source, AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getName())
                .writeInt((int) source.getMin())
                .writeInt((int) source.getMax())
                .writeDouble(source.getProbability());
    }

}
