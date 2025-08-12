package dev.matswuuu.beeswarm.hive.info.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hive.info.HiveInfoMenu;
import dev.matswuuu.beeswarm.hive.info.payload.HiveInfoOpenPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class HiveInfoMenuOpenPayloadListener implements PayloadListener<HiveInfoOpenPayload> {

    @Override
    public Class<HiveInfoOpenPayload> getObjectType() {
        return HiveInfoOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_INFO_SCREEN_OPEN;
    }

    @Override
    public void onMessageReceived(HiveInfoOpenPayload payload) {
        val beeTypeMap = payload.getBeeTypeMap();
        val bees = payload.getBees();
        val discoveredBees = payload.getDiscoveredBees();
        new HiveInfoMenu(beeTypeMap, bees, discoveredBees).open();
    }

}
