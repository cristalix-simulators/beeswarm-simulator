package dev.matswuuu.beeswarm.bee.ability.mark;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.bee.ability.mark.MarkAddPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MarkAddPayloadListener implements PayloadListener<MarkAddPayload> {

    AbilityMarkManager markManager;

    @Override
    public Class<MarkAddPayload> getObjectType() {
        return MarkAddPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.MARK_ADD;
    }

    @Override
    public void onMessageReceived(MarkAddPayload payload) {
        markManager.addMark(payload);
    }

}
