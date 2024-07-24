package dev.matswuuu.beeswarm.particle.field;

import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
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
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldBoostManager implements Manager {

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

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:field_boost_add", this::add);
        modTransferManager.registerChannel("bss:field_boost_rem", String.class, this::remove);
    }

    private void add(AdvancedByteBuf data) {
        val name = data.readString();
        val x1 = data.readDouble() + 1;
        val z1 = data.readDouble() + 1;
        val x2 = data.readDouble();
        val z2 = data.readDouble();
        val y = data.readDouble() + 1.1;

        val x = Math.abs(x1 - x2);
        val z = Math.abs(z1 - z2);

        val zone = new CubeParticleZone(new V3(x, 1, z));
        val mid = new V3((x1 + x2) / 2, y, (z1 + z2) / 2);
        val amount = (int) (x * z / 2);

        val particleSystem = new ParticleSystem();
        particleSystem.spawnParticleRepeat(particle, zone, mid, amount, 20);
        WorldContext.add(particleSystem);

        if (active.containsKey(name)) remove(name);
        active.put(name, particleSystem);
    }

    private void remove(String name) {
        val particleSystem = active.get(name);
        WorldContext.remove(particleSystem);
    }

}
