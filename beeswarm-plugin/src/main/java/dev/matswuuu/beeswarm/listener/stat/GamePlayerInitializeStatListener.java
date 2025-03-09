package dev.matswuuu.beeswarm.listener.stat;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.user.data.CountableStat;
import dev.matswuuu.beeswarm.user.data.Stat;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeStatListener {

    StatService statService;

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        var gamePlayerStatMap = gamePlayer.getStatMap();
        var defaultStatMap = statService.getDefaultStatMap();

        var args = new ArrayList<>();
        args.add(defaultStatMap.size());
        for (var e : defaultStatMap.entrySet()) {
            var name = e.getKey();
            var value = e.getValue();

            gamePlayerStatMap.put(name, value.clone());
            Collections.addAll(args,
                    name,
                    value.getDefaultValue(),
                    value instanceof CountableStat);
        }

        ModTransferManager.get().send(ModTransferChannel.STATS_LOAD, gamePlayer, args.toArray());
    }

}
