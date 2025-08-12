package dev.matswuuu.beeswarm.booster.handler;

import dev.matswuuu.beeswarm.booster.Booster;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface BoosterHandler {

    default boolean match(Booster booster) {
        return booster.getType() == getBoosterType();
    }

    Booster.Type getBoosterType();

    Collection<UUID> getPlayers(Booster booster);

    CompletableFuture<gg.cristalix.wada.component.booster.data.Booster> buildBooster(Booster booster);

    void applyBooster(Collection<Player> players, Booster booster);

    void removeBooster(Collection<Player> players, Booster booster);

    void extendBooster(Collection<Player> players, Booster booster, long milliseconds);

}
