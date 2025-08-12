package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotMenu;
import dev.matswuuu.beeswarm.hive.slot.payload.HiveSlotMenuOpenPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class HiveSlotMenuOpenPayloadListener implements PayloadListener<HiveSlotMenuOpenPayload> {

    @Override
    public Class<HiveSlotMenuOpenPayload> getObjectType() {
        return HiveSlotMenuOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_SLOT_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(HiveSlotMenuOpenPayload payload) {
        val beeIndex = payload.getBeeIndex();
        val beeData = payload.getBeeData();
        val beeTypeData = payload.getBeeTypeData();
        val items = payload.getItems();

        val currentScreen = Enginex.getCurrentScreen();
        if (currentScreen instanceof HiveSlotMenu) {
            val menu = (HiveSlotMenu) currentScreen;
            menu.update(beeIndex, beeData, beeTypeData, items);
        } else {
            val menu = new HiveSlotMenu();
            menu.update(beeIndex, beeData, beeTypeData, items);
            menu.open();
        }
    }

}
