package dev.matswuuu.beeswarm.battlepass.scheduled;

import dev.matswuuu.beeswarm.battlepass.BattlePassService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MissionUpdateScheduled {

    GamePlayerService gamePlayerService;
    BattlePassService battlePassService;

    @BukkitSync
    @Scheduled(fixedRate = 15, timeUnit = TimeUnit.SECONDS)
    public void updatePlayersMissions() {
        for (var gamePlayer : gamePlayerService.getOnlineGamePlayers(User.class)) {
            battlePassService.updateMissions(gamePlayer);
        }
    }

}
