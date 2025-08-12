package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotMenu;
import dev.matswuuu.beeswarm.hive.slot.payload.BeeFeedModalLoadPayload;
import dev.matswuuu.beeswarm.hive.slot.modal.BeeFeedModal;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class BeeFeedModalLoadPayloadListener implements PayloadListener<BeeFeedModalLoadPayload> {

    @Override
    public Class<BeeFeedModalLoadPayload> getObjectType() {
        return BeeFeedModalLoadPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_SLOT_FEED_BEE_MODAL_LOAD;
    }

    @Override
    public void onMessageReceived(BeeFeedModalLoadPayload payload) {
        val currentScreen = Enginex.getCurrentScreen();
        if (!(currentScreen instanceof HiveSlotMenu)) return;

        val hiveSlotMenu = (HiveSlotMenu) currentScreen;
        hiveSlotMenu.getFeedModal().load(payload);
    }

}
