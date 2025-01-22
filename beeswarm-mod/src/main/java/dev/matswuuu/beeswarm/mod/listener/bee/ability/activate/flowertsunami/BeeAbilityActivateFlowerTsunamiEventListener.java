package dev.matswuuu.beeswarm.mod.listener.bee.ability.activate.flowertsunami;

import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.service.bee.ability.FlowerTsunamiAbilityService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.xdark.clientapi.util.ParticleType;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.values.StableColorValue;
import gg.cristalix.particle.system.values.number.DoubleValue;
import gg.cristalix.particle.system.values.number.IntValue;
import gg.cristalix.particle.system.zone.PointParticleZone;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeAbilityActivateFlowerTsunamiEventListener implements EventListener<BeeAbilityActivateEvent> {

    private static final String KEY = "enable-flower-tsunami-particle";

    @AutowiredBean
    SettingsService settingsService;
    @AutowiredBean
    FlowerTsunamiAbilityService flowerTsunamiAbilityService;


    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().contains("flower-tsunami")) return;
        val enabled = settingsService.getBoolean(KEY);
        if (!enabled) return;

        val data = event.getData();
        val pos = data.readV3();
        val radius = data.readInt();
        val color = Palette.getByName(data.readString());
        flowerTsunamiAbilityService.spawnParticle(pos, radius, color);
    }

}
