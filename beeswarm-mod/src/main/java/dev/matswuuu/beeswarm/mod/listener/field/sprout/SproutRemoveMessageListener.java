package dev.matswuuu.beeswarm.mod.listener.field.sprout;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.service.hud.field.sprout.SproutHudInfoService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutRemoveMessageListener implements MessageListener<String> {

    @AutowiredBean
    SproutHudInfoService sproutHudInfoService;

    @Override
    public Class<String> getObjectType() {
        return String.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SPROUT_REMOVE;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, String object) {
        sproutHudInfoService.removeSprout(object);
    }

}
