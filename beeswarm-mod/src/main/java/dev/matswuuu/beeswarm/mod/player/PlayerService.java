package dev.matswuuu.beeswarm.mod.player;

import dev.matswuuu.beeswarm.mod.player.data.BeeSwarmGamePlayer;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.Enginex;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerService {

    Map<UUID, BeeSwarmGamePlayer> playerMap = new HashMap<>();

    public void addGamePlayer(BeeSwarmGamePlayer gamePlayer) {
        playerMap.put(gamePlayer.getPlayerId(), gamePlayer);
    }

    public BeeSwarmGamePlayer getGamePlayer(UUID playerId) {
        return playerMap.get(playerId);
    }

    public BeeSwarmGamePlayer getGamePlayer() {
        return getGamePlayer(Enginex.getPlayer().getUniqueID());
    }

}
