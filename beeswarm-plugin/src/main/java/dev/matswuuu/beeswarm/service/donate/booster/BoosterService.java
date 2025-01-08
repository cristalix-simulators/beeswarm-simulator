package dev.matswuuu.beeswarm.service.donate.booster;

import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import org.bukkit.Bukkit;
import ru.cristalix.wada.module.booster.Booster;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public interface BoosterService<T extends BoosterData> {

    Collection<UUID> getPlayers(BoosterData boosterData);

    CompletableFuture<Booster> buildBooster(T boosterData);

    boolean canApplyBooster(UUID playerId, BoosterData boosterData);

    void applyBooster(UUID playerId, T boosterData);

    default void applyBooster(BoosterData boosterData) {
        for (var playerId : getPlayers(boosterData))
            applyBooster(playerId, boosterData);
    }

    @SuppressWarnings("unchecked")
    default void applyBooster(UUID playerId, Object boosterData) {
        if (!canApplyBooster(playerId, (BoosterData) boosterData)) return;

        var player = Bukkit.getPlayer(playerId);
        if (player != null && player.isOnline()) {
            applyBooster(playerId, (T) boosterData);
            buildBooster((T) boosterData).thenAccept(booster -> booster.send(player));
        }
    }

    void removeBooster(UUID playerId, T boosterData);

    default void removeBooster(BoosterData boosterData) {
        for (var playerId : getPlayers(boosterData))
            removeBooster(playerId, boosterData);
    }

    @SuppressWarnings("unchecked")
    default void removeBooster(UUID playerId, Object boosterData) {
        if (canApplyBooster(playerId, (BoosterData) boosterData))
            removeBooster(playerId, (T) boosterData);
    }

}
