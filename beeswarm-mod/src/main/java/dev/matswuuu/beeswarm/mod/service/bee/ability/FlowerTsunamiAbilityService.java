package dev.matswuuu.beeswarm.mod.service.bee.ability;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.chat.SpecialChat;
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
import lombok.var;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.math.V3;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FlowerTsunamiAbilityService implements Manager {

    ParticleSystem particleSystem = new ParticleSystem();

    @JsonParticleData("/particles/bee/ability/flower-tsunami.json")
    @NonFinal
    ParticleData particleData;

    @Override
    public void initialize() {
        WorldContext.add(particleSystem);
    }

    public void spawnParticle(V3 mid, double radius, Color color) {
        val particleZone = new PointParticleZone(new V3(1, 1, 1));

        for (var d = 0; d <= 90; d++) {
            val particle = particleData.toBuilder()
                    .velocityX(new NumberValue(Math.cos(d)))
                    .velocityZ(new NumberValue(Math.sin(d)))
                    .color(new StableColorValue(color))
                    .lifeTicks(new NumberValue((int) (8 + 2 * radius)))
                    .build();
            particleSystem.spawnParticles(particle, particleZone, mid, 10);
        }
    }

}
