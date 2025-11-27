package dev.matswuuu.beeswarm.item.inventory.listener;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.item.UpdateAutoItemUsePayload;
import dev.matswuuu.beeswarm.settings.ConfigurationService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UpdateAutoItemUsePayloadListener implements PayloadListener<UpdateAutoItemUsePayload> {

    ConfigurationService configurationService;

    @Override
    public Class<UpdateAutoItemUsePayload> getObjectType() {
        return UpdateAutoItemUsePayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.UPDATE_AUTO_ITEM_USE;
    }

    @Override
    public void onMessageReceived(UpdateAutoItemUsePayload payload) {
        val removedItems = payload.getRemovedItems();
        val configJson = configurationService.getJson();
        val autoUsageJson = configJson.has("autoUsage") ?
                configJson.getAsJsonObject("autoUsage") : new JsonObject();
        for (val item : removedItems) {
            autoUsageJson.remove(item);
        }
    }

}
