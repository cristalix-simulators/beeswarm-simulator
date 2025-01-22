package dev.matswuuu.beeswarm.mod.listener.construction.sprinkler;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.construction.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.mod.data.particle.SprinklerParticleData;
import dev.matswuuu.beeswarm.mod.service.construction.sprinkler.SprinklerService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.particle.system.values.number.DoubleValue;
import gg.cristalix.particle.system.values.number.IntValue;
import gg.cristalix.particle.system.values.number.NumberValue;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprinklerPlaceMessageListener implements MessageListener<AdvancedByteBuf> {

    @AutowiredBean
    SprinklerService sprinklerService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.PLACE_SPRINKLER;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val sprinklerName = object.readString();
        val world = object.readString();
        val pos = object.readV3();
        val rate = object.readInt();

        val multiplier = (5 - rate) / 5D;
        val velocity = 0.15 + 0.15 * multiplier;
        val velocityValue = new NumberValue(velocity * -1, velocity);
        val lifeTicks = new NumberValue((int) (20 + 2 * multiplier));

        val texture = ItemBuilder.builder(Item.of(337))
                .count(1)
                .tagInfo("beeswarm", sprinklerName)
                .get();

        val particleData = new SprinklerParticleData(world, pos, velocityValue, lifeTicks, rate * 1_000L);
        val sprinkler = Sprinkler.builder()
                .texture(texture)
                .location(new Location(world, pos).subtract(0, 1.25, 0))
                .particleData(particleData)
                .build();
        sprinklerService.addSprinkler(sprinkler);
    }

}
