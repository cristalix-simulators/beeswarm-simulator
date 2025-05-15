package dev.matswuuu.beeswarm.player.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.player.message.PlayerBindsUpdateMessage;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import org.bukkit.entity.Player;
import ru.cristalix.wada.util.ModTransfer;

public class PlayerBindsUpdateMessageListener implements MessageListener<PlayerBindsUpdateMessage> {

    @Override
    public String getChannel() {
        return MessageChannel.PLAYER_BINDS_UPDATE;
    }

    @Override
    public void onPacketReceived(PlayerBindsUpdateMessage message) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(message.getPlayer());
        var binds = message.getBinds();

    }

}
