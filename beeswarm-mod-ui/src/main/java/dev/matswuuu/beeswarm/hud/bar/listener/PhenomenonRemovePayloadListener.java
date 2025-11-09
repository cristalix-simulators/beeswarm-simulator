package dev.matswuuu.beeswarm.hud.bar.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hud.bar.HudService;
import dev.matswuuu.beeswarm.hud.bar.PhenomenonElement;
import dev.matswuuu.beeswarm.payload.phenomenon.PhenomenonRemovePayload;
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
public class PhenomenonRemovePayloadListener
        implements PayloadListener<PhenomenonRemovePayload> {

    HudService hudService;

    @Override
    public Class<PhenomenonRemovePayload> getObjectType() {
        return PhenomenonRemovePayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.PHENOMENON_REMOVE;
    }

    @Override
    public void onMessageReceived(PhenomenonRemovePayload payload) {
        val phenomenonId = payload.getPhenomenonId();
        hudService.removePhenomenon(phenomenonId);
    }

}
