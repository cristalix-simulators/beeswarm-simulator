package dev.matswuuu.beeswarm.hud.listener.passive;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hud.PassiveAbilityElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarManager;
import dev.matswuuu.beeswarm.hud.effect.EffectsService;
import dev.matswuuu.beeswarm.payload.passive.PassiveAbilityUpdatePayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PassiveAbilityUpdatePayloadListener
        implements PayloadListener<PassiveAbilityUpdatePayload> {

    EffectsService effectsService;

    @Override
    public Class<PassiveAbilityUpdatePayload> getObjectType() {
        return PassiveAbilityUpdatePayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.PASSIVE_ABILITY_UPDATE;
    }

    @Override
    public void onMessageReceived(PassiveAbilityUpdatePayload payload) {
        for (val passiveAbility : payload.getRemovePassives()) {
            effectsService.removePassiveAbility(passiveAbility);
        }

        for (val e : payload.getAddPassives().entrySet()) {
            val passiveAbility = e.getKey();
            val passiveData = e.getValue();
            val cooldownStart = passiveData.getCooldownStart();
            val cooldownEnd = passiveData.getCooldownEnd();

            val element = new PassiveAbilityElement(passiveAbility, passiveData);
            element.setTimer(cooldownStart, cooldownEnd);
            effectsService.addPassiveAbility(element);
        }
    }

}
