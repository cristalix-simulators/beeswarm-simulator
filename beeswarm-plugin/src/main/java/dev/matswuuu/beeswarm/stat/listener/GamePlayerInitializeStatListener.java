package dev.matswuuu.beeswarm.stat.listener;

import dev.matswuuu.beeswarm.stat.StatService;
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
public class GamePlayerInitializeStatListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    StatService statService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.LOWEST;
    }

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        var statMap = gamePlayer.getStatMap();
        var registeredMap = statService.getRegisteredStatMap();
        var minValues = statService.getMinValues();
        var maxValues = statService.getMaxValues();

        statMap.setMinValueMap(minValues);
        statMap.setMaxValueMap(maxValues);

        for (var e : registeredMap.entrySet()) {
            var name = e.getKey();
            var value = e.getValue().copy();
            value.setValue(minValues.getOrDefault(name, 0f));
            statMap.put(name, value);
        }
    }

}

