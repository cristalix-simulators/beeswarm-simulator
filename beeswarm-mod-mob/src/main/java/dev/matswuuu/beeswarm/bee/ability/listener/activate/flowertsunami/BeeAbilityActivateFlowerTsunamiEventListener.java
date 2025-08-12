package dev.matswuuu.beeswarm.bee.ability.listener.activate.flowertsunami;

import dev.matswuuu.beeswarm.bee.ability.event.BeeAbilityActivateEvent;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.texture.RandomTexture;
import gg.cristalix.particle.system.values.StableColorValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.values.StableIntValue;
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

        val particleZone = new PointParticleZone(new V3());

        for (var d = 0; d <= 90; d++) {
            val particle = ParticleData.builder()
                    .size(new StableDoubleValue(0.1))
                    .velocityX(new StableDoubleValue(Math.cos(d)))
                    .velocityY(new StableDoubleValue(0.1))
                    .velocityZ(new StableDoubleValue(Math.sin(d)))
                    .velocityXCurve(
                            Curve.builder()
                                    .addPoint(0, 0)
                                    .addPoint(0.5, 0.15)
                                    .addPoint(1, 1)
                                    .build()
                    )
                    .velocityYCurve(
                            Curve.builder()
                                    .addPoint(0, 1)
                                    .addPoint(1, 1)
                                    .build()
                    )
                    .velocityZCurve(
                            Curve.builder()
                                    .addPoint(0, 0)
                                    .addPoint(0.5, 0.15)
                                    .addPoint(1, 1)
                                    .build()
                    )
                    .lookAtPlayer(true)
                    .color(new StableColorValue(color))
                    .lifeTicks(new StableIntValue((int) (8 + 2 * radius)))
                    .textureStorage(new RandomTexture(
                            ParticleTextures.SNOW_0,
                            ParticleTextures.SNOW_1,
                            ParticleTextures.SNOW_2
                    ))
                    .build();
            particleSystem.spawnParticles(particle, particleZone, pos, 10);
        }
    }

}
