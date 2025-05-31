package dev.matswuuu.beeswarm.battlepass.listener;

import dev.matswuuu.beeswarm.battlepass.BattlePassService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeBattlePassMissionUpdateEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    BattlePassService battlePassService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        battlePassService.updateMissions(gamePlayer);
    }

}
