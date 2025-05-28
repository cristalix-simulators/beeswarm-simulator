package dev.matswuuu.beeswarm.mod.listener.bee.ability.activate.bomb;

import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.xdark.clientapi.util.ParticleType;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeAbilityActivateBombListener implements EventListener<BeeAbilityActivateEvent> {

    SettingsService settingsService;

    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().contains("bomb")) return;

        val value = settingsService.getValue(SettingsOption.BOMB_PARTICLES);
        val particles = SettingsOption.getParticlesAmount(3, value.getAsInt());

        var spawn = false;
        if (particles == 1) {
            spawn = RandomUtils.nextBoolean();
        } else if (particles == 2) {
            spawn = true;
        }

        if (spawn) {
            val pos = event.getData().readV3();
            Enginex.getMinecraft().getParticleManager().spawnEffectParticle(
                    ParticleType.EXPLOSION_LARGE,
                    pos.getX(), pos.getY(), pos.getZ(),
                    0, 0, 0
            );
        }
    }

}
