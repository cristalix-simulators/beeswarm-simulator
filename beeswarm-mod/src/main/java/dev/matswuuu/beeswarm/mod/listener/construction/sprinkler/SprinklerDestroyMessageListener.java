package dev.matswuuu.beeswarm.mod.listener.construction.sprinkler;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.service.construction.sprinkler.SprinklerService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprinklerDestroyMessageListener implements MessageListener<AdvancedByteBuf> {

    @AutowiredBean
    SprinklerService sprinklerService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.DESTROY_SPRINKLER;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val world = object.readString();
        val x = object.readDouble();
        val y = object.readDouble();
        val z = object.readDouble();
        sprinklerService.removeSprinkler(world, x, y, z);
    }

}
