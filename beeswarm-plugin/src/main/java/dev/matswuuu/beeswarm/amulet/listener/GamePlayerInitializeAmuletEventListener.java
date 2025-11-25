package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.amulet.AmuletService;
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
        gamePlayer.getAmulets().getCurrent().entrySet().removeIf(e -> e.getValue().getName() == null);
        gamePlayer.getAmulets().getCurrent().replaceAll((n, a) -> {
            if (a.getLevel() > 250) {
                a.setLevel(250);
            }

            return a;
        });
        amuletService.normalizeAmulets(gamePlayer);

        for (var amulet : gamePlayer.getAmulets().values()) {
            statService.equipStative(gamePlayer, amulet);
        }
    }

}
