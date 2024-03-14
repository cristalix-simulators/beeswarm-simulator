package org.matswuuu.particle.field;

import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.texture.RandomTexture;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.RandomIntValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.values.StableIntValue;
import gg.cristalix.particle.system.zone.CubeParticleZone;
import gg.cristalix.particle.system.zone.PointParticleZone;
import kotlin.Pair;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FieldBoost {
    private final Map<String, Field> active = new HashMap<>();
    private final ParticleData particle = ParticleData.builder()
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

        Enginex.registerEvent(GameTickPre.class, event -> {
            val entries = active.entrySet();

            for (val e : entries) {
                val field = e.getValue();

                val particleSystem = field.getParticleSystem();
                val zone = field.getZone();
                val mid = field.getMid();
                val amount = field.getAmount();

                particleSystem.spawnParticles(particle, zone, mid, amount);
            }
        });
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

        val field = new Field(particleSystem, zone, mid, amount);
        active.put(name, field);
    }

    private void remove(ModTransfer data) {
        val name = data.readString();

        val field = active.get(name);
        if (field != null)
            WorldContext.remove(field.getParticleSystem());
    }
}
