package dev.matswuuu.beeswarm.mod.particle.sprinkler;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.hud.bind.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.hud.bind.hotbar.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.world.WorldManager;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.beeswarm.mod.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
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
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprinklerManager implements Manager, HotBarBind {

    @Getter
    OverlayBindElement element =
            new HotBarBindElement(4, Keyboard.KEY_4, "beeswarm.bind.place-sprinkler", "sprinkler");
    Set<SprinklerData> sprinklers = new HashSet<>();
    WorldManager worldManager;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.PLACE_SPRINKLER,
                this::add
        );
        modTransferManager.registerChannel(
                ModTransferChannel.DESTROY_SPRINKLER,
                this::remove
        );
    }

    @Override
    public void initialize() {
        val particleSystem = new ParticleSystem();
        WorldContext.add(particleSystem);

        val particle = ParticleData.builder()
                .size(new StableDoubleValue(0.3))
                .velocityY(new StableDoubleValue(-0.005))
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
                .lifeTicks(new StableIntValue(10))
                .textureStorage(new RandomTexture(
                        ParticleTextures.BUBBLE_POP_0,
                        ParticleTextures.BUBBLE_POP_1
                ))
                .build();

        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            val current = System.currentTimeMillis();
            for (val sprinkler : sprinklers) {
                if (!worldManager.getWorldName().equals(sprinkler.getWorld()) ||
                        sprinkler.getLast() > current - sprinkler.getRate()) continue;

                val layers = sprinkler.getLayers();
                val index = sprinkler.getCurrentLayer();

                if (layers.size() <= index) {
                    sprinkler.setLast(current);
                    sprinkler.setCurrentLayer(0);
                    continue;
                }

                for (val l : layers.get(index)) {
                    if (EntityUtil.getPlayerV3().squaredDistance(l) > 256) continue;
                    particleSystem.spawnParticles(particle, new CubeParticleZone(new V3(1, 0.3, 1)), l.clone().add(0, 0.5, 0), 3);
                }

                sprinkler.setCurrentLayer(index + 1);
            }
        }, 0, 125, TimeUnit.MILLISECONDS);
    }

    private void add(AdvancedByteBuf data) {
        val world = data.readString();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        val rate = data.readInt();
        val radius = data.readInt();

        val layers = new ArrayList<List<V3>>();
        for (int i = 1; i <= radius; i++) {
            val area = Utils.getOutVolume(new V3(x + i, y, z + i), new V3(x - i, y, z - i));
            layers.add(area);
        }

        val sprinklerData = new SprinklerData(world, x, y, z, rate * 1_000);
        sprinklerData.getLayers().addAll(layers);
        sprinklers.add(sprinklerData);
    }

    private void remove(AdvancedByteBuf data) {
        val world = data.readString();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        sprinklers.removeIf(v -> v.getWorld().equals(world)
                && v.getX() == x && v.getY() == y && v.getZ() == z);
    }

    @Override
    public void onPress() {
        CommandUtils.sendCommand("placesprinkler");
    }

}
