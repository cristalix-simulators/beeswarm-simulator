package dev.matswuuu.beeswarm.glossary.listener;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.glossary.GlossaryService;
import dev.matswuuu.beeswarm.glossary.payload.GlossaryPageLoadPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlossaryOpenMenuPayloadListener implements PayloadListener<JsonObject> {

    GlossaryService glossaryService;

    @Override
    public Class<JsonObject> getObjectType() {
        return JsonObject.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.GLOSSARY_OPEN_MENU;
    }
    @Override
    public void onMessageReceived(JsonObject json) {
        glossaryService.open();
    }

}
