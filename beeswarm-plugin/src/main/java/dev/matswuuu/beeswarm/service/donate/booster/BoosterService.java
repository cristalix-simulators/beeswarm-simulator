package dev.matswuuu.beeswarm.service.donate.booster;

import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterType;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.annotation.message.ByteBufConstructor;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import dev.matswuuu.sprukkit.library.message.listener.PacketListener;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.core.ResolvableType;
import org.springframework.util.Assert;
import ru.cristalix.wada.module.booster.Booster;

import java.lang.reflect.Constructor;
import java.util.*;

public interface BoosterService<T extends BoosterData> {

    Collection<UUID> getPlayers(BoosterData boosterData);

    Booster buildBooster(T boosterData);

    boolean canApplyBooster(UUID playerId, BoosterData boosterData);

    void applyBooster(UUID playerId, T boosterData);

    default void applyBooster(BoosterData boosterData) {
        for (var playerId : getPlayers(boosterData))
            applyBooster(playerId, boosterData);
    }

    @SuppressWarnings("unchecked")
    default void applyBooster(UUID playerId, Object boosterData) {
        if (canApplyBooster(playerId, (BoosterData) boosterData)) {
            var player = Bukkit.getPlayer(playerId);
            if (player != null && player.isOnline()) {
                applyBooster(playerId, (T) boosterData);
                buildBooster((T) boosterData).send(player);
            }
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
