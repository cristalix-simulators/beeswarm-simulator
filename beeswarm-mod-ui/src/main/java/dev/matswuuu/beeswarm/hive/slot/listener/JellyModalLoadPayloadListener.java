package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotMenu;
import dev.matswuuu.beeswarm.payload.hive.jelly.LoadJellyModalPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class JellyModalLoadPayloadListener implements PayloadListener<LoadJellyModalPayload> {

    @Override
    public Class<LoadJellyModalPayload> getObjectType() {
        return LoadJellyModalPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_SLOT_JELLY_MODAL_LOAD;
    }

    @Override
    public void onMessageReceived(LoadJellyModalPayload payload) {
        val currentScreen = Enginex.getCurrentScreen();
        if (!(currentScreen instanceof HiveSlotMenu)) return;

        val hiveSlotMenu = (HiveSlotMenu) currentScreen;
        hiveSlotMenu.getJellyModal().load(payload);
    }

}
