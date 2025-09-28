package dev.matswuuu.beeswarm.field.scheduled;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldIntersectionScheduled {

    GamePlayerService gamePlayerService;
    FieldService fieldService;

    @Scheduled(fixedRate = 50)
    public void run() {
        for (var gamePlayer : gamePlayerService.<User>getOnlineGamePlayers()) {
            var player = gamePlayer.getPlayer();
            var playerLocation = player.getLocation();

            var flowerBlock = fieldService.getFlowerBlock(playerLocation);
            if (flowerBlock == null) {
                gamePlayer.setCurrentField(null);
                gamePlayer.setCurrentBlock(null);
            } else {
                var field = fieldService.getField(flowerBlock);
                gamePlayer.setCurrentBlock(flowerBlock);
                if (!field.equals(gamePlayer.getCurrentField())) {
                    gamePlayer.setCurrentField(field);
                }
            }
        }
    }

}
