package org.matswuuu.particle.field;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.texture.RandomTexture;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.values.StableIntValue;
import gg.cristalix.particle.system.zone.CubeParticleZone;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldBoost {

    Map<String, ParticleSystem> active = new HashMap<>();
    ParticleData particle = ParticleData.builder()
            .size(new StableDoubleValue(0.1))
            .velocityY(new StableDoubleValue(0.005))
            .rotationZ(new RandomDoubleValue(0, 360))
            .rotationZVelocity(new RandomDoubleValue(-2, 2))
            .rotationZVelocityCurve(
                    Curve.builder()
                            .addPoint(0, 1)
                            .addPoint(0.5, -1)
                            .addPoint(1, 1)
                            .build()
            )
            .lookAtPlayer(true)
            .lifeTicks(new StableIntValue(25))
            .textureStorage(new RandomTexture(
                    ParticleTextures.SNOW_0,
                    ParticleTextures.SNOW_1,
                    ParticleTextures.SNOW_2
            ))
            .build();

    public FieldBoost() {
        ModTransfer.registerChannel("bss:field_boost_add", this::add);
        ModTransfer.registerChannel("bss:field_boost_rem", this::remove);
    }

    private void add(ModTransfer data) {
        val particleSystem = new ParticleSystem();
        WorldContext.add(particleSystem);

        val name = data.readString();
        val x1 = data.readInt() + 1;
        val z1 = data.readInt() + 1;
        val x2 = data.readInt();
        val z2 = data.readInt();
        val y = data.readInt() + 1.1;

        val x = Math.abs(x1 - x2);
        val z = Math.abs(z1 - z2);

        val zone = new CubeParticleZone(new V3(x, 1, z));
        val mid = new V3((double) (x1 + x2) / 2, y, (double) (z1 + z2) / 2);
        val amount = x * z / 2;

        particleSystem.spawnParticleRepeat(particle, zone, mid, amount, 20);
        active.put(name, particleSystem);
    }

    private void remove(ModTransfer data) {
        val name = data.readString();

        val particleSystem = active.get(name);
        WorldContext.remove(particleSystem);
    }
}
