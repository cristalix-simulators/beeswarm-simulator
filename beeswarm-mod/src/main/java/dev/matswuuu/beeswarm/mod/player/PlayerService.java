package dev.matswuuu.beeswarm.mod.player;

import dev.matswuuu.beeswarm.mod.player.data.PlayerData;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.xdark.clientapi.entity.EntityPlayer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerService {

    Map<UUID, PlayerData> playerMap = new HashMap<>();

    public void addPlayerData(UUID playerId, PlayerData data) {
        playerMap.put(playerId, data);
    }

    public PlayerData getPlayerData(UUID playerId) {
        return playerMap.getOrDefault(playerId, new PlayerData());
    }

    public PlayerData getPlayerData() {
        return getPlayerData(Enginex.getPlayer().getUniqueID());
    }

}
