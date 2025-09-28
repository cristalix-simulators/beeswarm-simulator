package dev.matswuuu.beeswarm.amulet.history;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.amulet.history.OpenAmuletHistoryMenuPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class OpenHistoryAmuletMenuPayloadListener
        implements PayloadListener<OpenAmuletHistoryMenuPayload> {

    @Override
    public Class<OpenAmuletHistoryMenuPayload> getObjectType() {
        return OpenAmuletHistoryMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_HISTORY_SCREEN_OPEN;
    }

    @Override
    public void onMessageReceived(OpenAmuletHistoryMenuPayload payload) {
        val amulets = payload.getAmulets();
        val price = payload.getPrice();
        val discount = payload.getDiscount();
        new HistoryAmuletMenu(amulets, price, discount).open();
    }

}
