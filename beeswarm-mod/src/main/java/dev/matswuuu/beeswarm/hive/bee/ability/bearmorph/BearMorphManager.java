package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BearMorphManager implements Manager {

    ResourceLocation originalSkin;

    @Override
    public void initialize() {
        originalSkin = Enginex.getPlayer().getPlayerInfo().getLocationSkin();
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_BEE_TOKEN_BEAR_MORPH,
                this::setSkin
        );
    }

    private void setSkin(AdvancedByteBuf data) {
        val player = Enginex.getPlayer();
        player.setRenderTexture(ResourceLocation.of(data.readString()));
        Enginex.getClientApi().syncExecutorService().schedule(() ->
                player.setRenderTexture(originalSkin), data.readInt(), TimeUnit.SECONDS);
    }

}
