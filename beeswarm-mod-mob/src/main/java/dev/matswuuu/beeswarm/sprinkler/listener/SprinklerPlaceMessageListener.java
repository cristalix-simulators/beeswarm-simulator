package dev.matswuuu.beeswarm.sprinkler.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.sprinkler.SprinklerService;
import dev.matswuuu.beeswarm.sprinkler.Sprinkler;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.StableIntValue;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Objects;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprinklerPlaceMessageListener implements MessageListener<AdvancedByteBuf> {

    SprinklerService sprinklerService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.PLACE_SPRINKLER;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val sprinklerName = object.readString();
        val world = object.readString();
        val pos = object.readV3();
        val rate = object.readInt();

        val hashId = Objects.hash(world, pos.getX(), pos.getY(), pos.getZ());

        val multiplier = (5 - rate) / 5D;
        val velocity = 0.15 + 0.15 * multiplier;
        val velocityValue = new RandomDoubleValue(velocity * -1, velocity);
        val lifeTicks = new StableIntValue((int) (20 + 2 * multiplier));

        val texture = ItemBuilder.builder(Items.CLAY_BALL)
                .count(1)
                .tagInfo("beeswarm", sprinklerName)
                .get();

        val sprinkler = Sprinkler.builder()
                .hashId(hashId)
                .velocity(velocityValue)
                .lifeTicks(lifeTicks)
                .rate(rate)
                .texture(texture)
                .location(new Location(world, pos).subtract(0, 1.25, 0))
                .build();
        sprinklerService.addSprinkler(sprinkler);
    }

}
