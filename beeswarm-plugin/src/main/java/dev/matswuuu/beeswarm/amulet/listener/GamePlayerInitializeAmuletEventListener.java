package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeAmuletEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    AmuletService amuletService;
    StatService statService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.LOW;
    }

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        amuletService.normalizeAmulets(gamePlayer);
        gamePlayer.getEquipment().values().stream()
                .map(gamePlayer::getItem)
                .filter(item -> item instanceof Amulet)
                .forEach(amulet -> statService.equipStative(gamePlayer, (Stative) amulet));
    }

}
