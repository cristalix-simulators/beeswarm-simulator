package org.matswuuu.particle.field;

import dev.xdark.clientapi.event.lifecycle.GameTickPre;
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
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SprinklerManager {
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
                    ParticleTextures.BUBBLE,
                    ParticleTextures.BUBBLE_POP_0,
                    ParticleTextures.BUBBLE_POP_1,
                    ParticleTextures.BUBBLE_POP_2,
                    ParticleTextures.BUBBLE_POP_3,
                    ParticleTextures.BUBBLE_POP_4
            ))
            .build();

    public SprinklerManager() {
        val particleSystem = new ParticleSystem();
        WorldContext.add(particleSystem);

        val zone = new CubeParticleZone(new V3(24, 16, 24));

//        Enginex.registerEvent(GameTickPre.class, event -> {
//            particleSystem.spawnParticles(cherryParticle, snowZone, V3.playerPos.clone().add(0, 6, 0), 6);
//        });

        ModTransfer.registerChannel("bss:sprinkler_area", this::loadSprinklerArea);
    }

    private void loadSprinklerArea(ModTransfer data) {
        val radius = data.readInt();
        val x1 = data.readInt();
        val z1 = data.readInt();
        val x2 = data.readInt();
        val z2 = data.readInt();
        val y = data.readInt();

        val topX = Math.max(x1, x2);
        val botX = Math.min(x1, x2);

        val topZ = Math.max(z1, z2);
        val botZ = Math.min(z1, z2);

        val length = Math.abs(x1 - x2);
        val layers = new ArrayList<List<V3>>();
        val area = Utils.getVolume(new V3(x1, y, z1), new V3(x2, y, z2));

//        x1 x2   z1 z2   x1 z1   x2 z2

        val size = area.size();

        for (int i = 0; i < radius; i++) {
            val layer = new HashSet<>();
            val currentRadius = radius - i;

            layer.add(area.get(0));
            layer.add(area.get(size - 1));
            layer.add(currentRadius * 2 - 1);
            layer.add(size - currentRadius * 2);
        }
    }
}
