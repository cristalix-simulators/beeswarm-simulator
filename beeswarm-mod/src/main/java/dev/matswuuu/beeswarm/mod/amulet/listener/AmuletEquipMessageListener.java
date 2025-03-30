package dev.matswuuu.beeswarm.mod.amulet.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.amulet.service.AmuletService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletEquipMessageListener implements MessageListener<Amulet> {

    AmuletService amuletService;

    @Override
    public Class<Amulet> getObjectType() {
        return Amulet.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_EQUIP;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, Amulet object) {
        amuletService.updateAmulet(object);
    }

}
