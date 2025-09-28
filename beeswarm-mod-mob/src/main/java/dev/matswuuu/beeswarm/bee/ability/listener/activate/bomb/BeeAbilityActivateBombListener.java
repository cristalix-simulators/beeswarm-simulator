package dev.matswuuu.beeswarm.bee.ability.listener.activate.bomb;

import dev.matswuuu.beeswarm.ald.settings.SettingsServiceImpl;
import dev.matswuuu.beeswarm.bee.ability.event.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.util.RandomUtils;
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

    SettingsServiceImpl settingsService;

    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().contains("bomb")) return;

        val index = settingsService.getInt(Settings.BOMB_PARTICLES);

        var spawn = false;
        if (index == 0) {
            spawn = true;
        } else if (index == 1) {
            spawn = RandomUtils.nextBoolean();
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
