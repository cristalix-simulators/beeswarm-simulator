package dev.matswuuu.beeswarm.booster.handler;

import dev.matswuuu.beeswarm.booster.Booster;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.ModTransfer;
import ru.cristalix.wada.util.WadaUtil;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public interface BoosterHandler {

    default boolean match(Booster booster) {
        return booster.getType() == getBoosterType();
    }

    Booster.Type getBoosterType();

    Collection<UUID> getPlayers(Booster booster);

    CompletableFuture<ru.cristalix.wada.module.booster.Booster> buildBooster(Booster booster);

    void applyBooster(Collection<Player> players, Booster booster);

    void removeBooster(Collection<Player> players, Booster booster);

    void extendBooster(Collection<Player> players, Booster booster, long milliseconds);

}
