package dev.matswuuu.beeswarm.player.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.player.message.PlayerBindsUpdateMessage;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import ru.cristalix.wada.util.ModTransfer;

public class PlayerBindsUpdateMessageListener implements MessageListener {

    @Override
    public String getChannel() {
        return MessageChannel.PLAYER_BINDS_UPDATE;
    }

    public void onReceived(Player player, PlayerBindsUpdateMessage message) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var binds = message.getBinds();


    }

}
