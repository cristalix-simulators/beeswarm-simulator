package dev.matswuuu.beeswarm.player.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.PlayerData;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeGamePlayerLoadEventListener {

    BeeSwarmGamePlayerService playerService;

    @GenericEventHandler
    public void onEvent(GamePlayerInitializeEvent<User> event) throws JsonProcessingException {
        var gamePlayer = event.getGamePlayer();
        playerService.updatePlayerData(gamePlayer, PlayerData.getIDs());
    }

}
