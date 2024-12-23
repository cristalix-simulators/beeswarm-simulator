package dev.matswuuu.beeswarm.mod.listener.field.sprout;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import dev.matswuuu.beeswarm.mod.service.hud.field.sprout.SproutHudInfoService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutSpawnMessageListener implements MessageListener<Sprout> {

    @AutowiredBean
    SproutHudInfoService sproutHudInfoService;

    @Override
    public Class<Sprout> getObjectType() {
        return Sprout.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SPROUT_SPAWN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, Sprout object) {
        sproutHudInfoService.addSprout(object);
    }

}
