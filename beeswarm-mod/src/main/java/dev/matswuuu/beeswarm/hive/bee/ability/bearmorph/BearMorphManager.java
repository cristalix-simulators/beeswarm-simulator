package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import dev.matswuuu.sprukkit.mod.resource.ResourceLoader;
import dev.matswuuu.sprukkit.mod.resource.texture.TextureManager;
import dev.matswuuu.sprukkit.mod.util.FileUtil;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.nio.file.Files;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BearMorphManager implements Manager {

    ResourceLocation originalSkin;

    @Override
    public void initialize() {
        val uuid = Enginex.getPlayer().getUniqueID();
        val hash = "skin-" + uuid;
        ManagerInjector.getInstance().get(ResourceLoader.class)
                .load("https://webdata.c7x.dev/textures/skin/" + uuid, hash, hash);
        originalSkin = ResourceLocation.of(hash);
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_BEE_TOKEN_BEAR_MORPH,
                this::setSkin
        );
    }

    @SneakyThrows
    @Override
    public void disable() {
        val uuid = Enginex.getPlayer().getUniqueID();
        val textureManager = ManagerInjector.getInstance().get(TextureManager.class);
        Files.deleteIfExists(textureManager.getPath().resolve("skin-" + uuid));
    }

    private void setSkin(AdvancedByteBuf data) {
        val player = Enginex.getPlayer();
        player.setRenderTexture(ResourceLocation.of(data.readString()));
        Enginex.getClientApi().syncExecutorService().schedule(() ->
                player.setRenderTexture(originalSkin), data.readInt(), TimeUnit.SECONDS);
    }

}
