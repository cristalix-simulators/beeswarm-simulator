package dev.matswuuu.beeswarm.mod.player.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.player.PlayerService;
import dev.matswuuu.beeswarm.mod.player.data.BeeSwarmGamePlayer;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDataLoadMessageListener implements MessageListener<BeeSwarmGamePlayer> {

    PlayerService playerService;

    @Override
    public Class<BeeSwarmGamePlayer> getObjectType() {
        return BeeSwarmGamePlayer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.PLAYER_DATA_LOAD;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, BeeSwarmGamePlayer object) {
        playerService.addGamePlayer(object);
    }

}
