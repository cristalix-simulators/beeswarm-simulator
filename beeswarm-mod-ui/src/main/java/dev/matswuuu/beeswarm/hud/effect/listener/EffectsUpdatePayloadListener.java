package dev.matswuuu.beeswarm.hud.effect.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hud.effect.EffectService;
import dev.matswuuu.beeswarm.payload.effect.EffectsUpdatePayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EffectsUpdatePayloadListener
        implements PayloadListener<EffectsUpdatePayload> {

    EffectService effectService;

    @Override
    public Class<EffectsUpdatePayload> getObjectType() {
        return EffectsUpdatePayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.EFFECT_UPDATE;
    }

    @Override
    public void onMessageReceived(EffectsUpdatePayload payload) {
        val toRemove = payload.getRemoveEffects();
        for (val effectId : toRemove) {
            effectService.removeEffect(effectId);
        }

        val toAdd = payload.getAddEffects();
        for (val effect : toAdd) {
            effectService.addEffect(effect);
        }
    }

}
