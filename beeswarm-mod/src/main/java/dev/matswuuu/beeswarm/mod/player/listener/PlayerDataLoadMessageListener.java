package dev.matswuuu.beeswarm.mod.player.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.PlayerData;
import dev.matswuuu.beeswarm.mod.element.event.GamePlayerUpdateEvent;
import dev.matswuuu.beeswarm.mod.player.PlayerService;
import dev.matswuuu.beeswarm.mod.player.data.BeeSwarmGamePlayer;
import dev.matswuuu.beeswarm.mod.screen.inventory.profile.PlayerProfileElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDataLoadMessageListener implements MessageListener<AdvancedByteBuf> {

    PlayerService playerService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.PLAYER_DATA_LOAD;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val playerId = object.readUUID();
        var gamePlayer = playerService.getGamePlayer(playerId);
        if (gamePlayer == null) {
            gamePlayer = new BeeSwarmGamePlayer(playerId);
            playerService.addGamePlayer(gamePlayer);
        }

        while (object.isReadable()) {
            val index = object.readByte();
            if (index == PlayerData.VIP) {
                val vipUntil = object.readLong();
                gamePlayer.setVipUntil(vipUntil);
            } else if (index == PlayerData.PERKS) {
                val perks = object.readStringList();
                gamePlayer.setPerks(perks);
            }
        }

        Enginex.getComponentManager().fireComponentEvent(new GamePlayerUpdateEvent(gamePlayer));
    }

}
