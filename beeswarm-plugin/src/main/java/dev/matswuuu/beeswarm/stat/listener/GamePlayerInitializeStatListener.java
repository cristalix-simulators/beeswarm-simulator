package dev.matswuuu.beeswarm.stat.listener;

import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.SerializationUtils;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeStatListener {

    StatService statService;

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        var statMap = gamePlayer.getStatMap();
        var registeredMap = statService.getRegisteredStatMap();
        var defaultValues = statService.getDefaultValues();

        for (var e : registeredMap.entrySet()) {
            var name = e.getKey();
            var value = e.getValue().copy();
            value.setValue(defaultValues.getOrDefault(name, 0f));
            statMap.put(name, value);
        }
    }

}

