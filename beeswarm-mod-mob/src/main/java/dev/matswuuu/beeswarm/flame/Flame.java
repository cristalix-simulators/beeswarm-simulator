package dev.matswuuu.beeswarm.flame;

import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.texture.AnimatedTexture;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.StableColorValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.values.StableIntValue;
import lombok.Value;

@Value
public class Flame {

    V3 pos;
    long removeTime;
    ParticleData particleData;

    public Flame(V3 pos, double size, long removeTime) {
        this.pos = pos;
        this.removeTime = removeTime;
        this.particleData = ParticleData.builder()
                .size(new StableDoubleValue(size))
                .colorACurve(
                        Curve.builder()
                                .addPoint(0, 1)
                                .addPoint(0.6, 1)
                                .addPoint(1, 0)
                                .build()
                )
                .velocity(new RandomDoubleValue(-0.01, 0.01))
                .velocityCurve(
                        Curve.builder()
                                .addPoint(0, 1)
                                .addPoint(0.3, 1)
                                .addPoint(0.5, 0)
                                .addPoint(1, 0)
                                .build()
                )
                .velocityY(new StableDoubleValue(0.05))
                .velocityYCurve(
                        Curve.builder()
                                .addPoint(0, 1)
                                .addPoint(1, 0.5)
                                .build()
                )
                .lookAtPlayer(true)
                .lifeTicks(new StableIntValue(20))
                .color(new StableColorValue(Palette.WHITE))
                .textureStorage(
                        AnimatedTexture.builder()
                                .addPoint(0, ParticleTextures.TEPHRA_FLAME_0)
                                .addPoint(0.2, ParticleTextures.TEPHRA_FLAME_1)
                                .addPoint(0.4, ParticleTextures.TEPHRA_FLAME_2)
                                .addPoint(0.6, ParticleTextures.TEPHRA_FLAME_3)
                                .addPoint(0.8, ParticleTextures.TEPHRA_FLAME_4)
                                .addPoint(1, ParticleTextures.TEPHRA_FLAME_5)
                                .build()
                )
                .build();
    }

}
