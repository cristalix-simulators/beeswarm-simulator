package dev.matswuuu.beeswarm.booster.handler;

import dev.matswuuu.beeswarm.booster.Booster;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface BoosterHandler<T extends Booster> {

    Collection<UUID> getPlayers(T booster);

    CompletableFuture<ru.cristalix.wada.module.booster.Booster> buildBooster(T booster);

    boolean canApplyBooster(UUID playerId, Booster booster);

    void applyBooster(Collection<UUID> playerIds, T booster);

    void removeBooster(Collection<UUID> playerIds, T booster);

    default void applyBooster(Booster booster) {
//        for (var playerId : getPlayers(booster))
//            applyBooster(playerId, booster);
    }

//    @SuppressWarnings("unchecked")
//    default void applyBooster(UUID playerId, Object booster) {
//        if (!canApplyBooster(playerId, (booster) booster)) return;
//
//        var player = Bukkit.getPlayer(playerId);
//        if (player != null && player.isOnline()) {
//            applyBooster(playerId, (T) booster);
//            buildBooster((T) booster).thenAccept(booster -> booster.send(player));
//        }
//    }
//
//    void removeBooster(UUID playerId, Booster booster);
//
//    default void removeBooster(Booster booster) {
//        for (var playerId : getPlayers(booster))
//            removeBooster(playerId, booster);
//    }
//
//    @SuppressWarnings("unchecked")
//    default void removeBooster(UUID playerId, Object booster) {
//        if (canApplyBooster(playerId, (booster) booster))
//            removeBooster(playerId, (Booster) booster);
//    }

}
