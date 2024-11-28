package dev.matswuuu.beeswarm.mod.listener.bee.ability.activate.bomb;

import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.xdark.clientapi.util.ParticleType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeAbilityActivateBombListener implements EventListener<BeeAbilityActivateEvent> {

    @AutowiredBean
    SettingsService settingsService;

    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().contains("bomb")) return;

        val enabled = settingsService.getBoolean("enable-bomb-particle");
        if (enabled) {
            val pos = event.getData().readV3();

            Enginex.getMinecraft().getParticleManager().spawnEffectParticle(
                    ParticleType.EXPLOSION_LARGE,
                    pos.getX(), pos.getY(), pos.getZ(),
                    0, 0, 0
            );
        }
    }

}
