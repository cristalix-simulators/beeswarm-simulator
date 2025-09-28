package dev.matswuuu.beeswarm.ald.field;

import dev.matswuuu.beeswarm.MessageChannel;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutSpawnMessageListener implements MessageListener<Sprout> {

    SproutService sproutService;

    @Override
    public Class<Sprout> getObjectType() {
        return Sprout.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.SPROUT_SPAWN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, Sprout object) {
        sproutService.addSprout(object);
    }

}
