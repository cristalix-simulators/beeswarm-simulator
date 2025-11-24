package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.user.data.User;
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

    @Override
    public EventPriority getPriority() {
        return EventPriority.LOWEST;
    }

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        gamePlayer.getAmulets().getCurrent().entrySet().removeIf(e -> e.getValue().getName() == null);
        gamePlayer.getAmulets().getCurrent().replaceAll((n, a) -> {
            if (a.getLevel() > 250) {
                a.setLevel(250);
            }

            return a;
        });
        amuletService.normalizeAmulets(gamePlayer);

        for (var amulet : gamePlayer.getAmulets().values()) {
            new StativeEquippedEvent<>(gamePlayer, amulet).callEvent();
        }
    }

}
