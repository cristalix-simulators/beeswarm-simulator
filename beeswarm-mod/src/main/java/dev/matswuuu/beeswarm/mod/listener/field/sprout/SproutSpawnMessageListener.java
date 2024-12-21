package dev.matswuuu.beeswarm.mod.listener.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.SproutTextInfo;
import dev.matswuuu.beeswarm.mod.service.field.FieldService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.renderer.contexts.Overlay;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutSpawnMessageListener implements MessageListener<SproutTextInfo> {

    @AutowiredBean
    FieldService fieldService;

    @Override
    public Class<SproutTextInfo> getObjectType() {
        return SproutTextInfo.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SPROUT_SPAWN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, SproutTextInfo object) {
        Overlay.add(object);
        fieldService.getField(object.getField()).setSprout(object);
    }

}
