package dev.matswuuu.beeswarm.bee.ability.listener.activate.flowertsunami;

import dev.matswuuu.beeswarm.bee.ability.event.BeeAbilityActivateEvent;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.annotations.JsonParticleData;
import gg.cristalix.particle.system.values.StableColorValue;
import gg.cristalix.particle.system.values.number.NumberValue;
import gg.cristalix.particle.system.zone.PointParticleZone;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.color.palette.Palette;
import lombok.var;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeAbilityActivateFlowerTsunamiEventListener implements EventListener<BeeAbilityActivateEvent> {

    ParticleSystem particleSystem = new ParticleSystem();

    @JsonParticleData("/particles/bee/ability/flower-tsunami.json")
    @NonFinal
    ParticleData particleData;

    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().contains("flower-tsunami")) return;

        val data = event.getData();
        val pos = data.readV3();
        val radius = data.readDouble();
        val color = Palette.getByName(data.readString());

        val particleZone = new PointParticleZone();

        for (var d = 0; d <= 90; d++) {
            val particle = particleData.toBuilder()
                    .velocityX(new NumberValue(Math.cos(d)))
                    .velocityZ(new NumberValue(Math.sin(d)))
                    .color(new StableColorValue(color))
                    .lifeTicks(new NumberValue((int) (8 + 2 * radius)))
                    .build();
            particleSystem.spawnParticles(particle, particleZone, pos, 10);
        }
    }

}
