package dev.matswuuu.beeswarm.hud.bar.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hud.bar.HudService;
import dev.matswuuu.beeswarm.hud.bar.PhenomenonElement;
import dev.matswuuu.beeswarm.payload.phenomenon.PhenomenonStartPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PhenomenonStartPayloadListener
        implements PayloadListener<PhenomenonStartPayload> {

    HudService hudService;

    @Override
    public Class<PhenomenonStartPayload> getObjectType() {
        return PhenomenonStartPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.PHENOMENON_START;
    }

    @Override
    public void onMessageReceived(PhenomenonStartPayload payload) {
        val phenomenonId = payload.getPhenomenonId();
        val localizedName = payload.getLocalizedName();
        val texture = payload.getTexture();
        val description = payload.getDescription();
        val startTime = payload.getStartTime();
        val endTime = payload.getEndTime();
        val element = new PhenomenonElement(localizedName, texture, description);
        element.setTimer(startTime, endTime);
        element.setId(phenomenonId);
        hudService.addPhenomenon(element);
    }

}
