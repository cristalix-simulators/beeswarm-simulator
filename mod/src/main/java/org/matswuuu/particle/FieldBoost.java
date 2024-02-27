package org.matswuuu.particle;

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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class FieldBoost {
    private static final HashMap<V3, Pair<V3, ParticleSystem>> active = new HashMap<>();
    private static final ParticleData particle = ParticleData.builder()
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

    public static void initialize() {
        Enginex.registerEvent(GameTickPre.class, event -> active.forEach((p1, pair) -> {
            val p2 = pair.getFirst();
            val topX = Math.max(p1.getX(), p2.getX());
            val botX = Math.min(p1.getX(), p2.getX());

            val topZ = Math.max(p1.getZ(), p2.getZ());
            val botZ = Math.min(p1.getZ(), p2.getZ());

            val zone = new CubeParticleZone(new V3(1, 1, 1));

            for (double x = botX; x <= topX; x++) {
                for (double z = botZ; z <= topZ; z++) {
                    pair.getSecond().spawnParticles(particle, zone, new V3(x, p1.getY(), z), 1);
                }
            }
        }));
    }

    public static void add(ModTransfer data) {
        val particleSystem = new ParticleSystem();
        WorldContext.add(particleSystem);

        val x1 = data.readInt() + 0.5;
        val z1 = data.readInt() + 0.5;
        val x2 = data.readInt() + 0.5;
        val z2 = data.readInt() + 0.5;
        val y = data.readInt() + 1.1;

        val pos1 = new V3(x1, y, z1);
        val pos2 = new V3(x2, y, z2);

        active.put(pos1, new Pair<>(pos2, particleSystem));
    }

    public static void remove(ModTransfer data) {
        val x = data.readInt() + 0.5;
        val y = data.readInt() + 1.1;
        val z = data.readInt() + 0.5;

        val pos1 = new V3(x, y, z);

        val particleSystem = active.get(pos1);
        if (particleSystem != null) WorldContext.remove(particleSystem.getSecond());
    }
}
