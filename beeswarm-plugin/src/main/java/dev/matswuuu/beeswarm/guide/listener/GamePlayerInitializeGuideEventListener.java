package dev.matswuuu.beeswarm.guide.listener;

import dev.matswuuu.beeswarm.guide.GuideService;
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
public class GamePlayerInitializeGuideEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    GuideService guideService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        var stageIndex = gamePlayer.getGuideState().getIndex();
        if (stageIndex != -1) {
            guideService.start(gamePlayer, stageIndex);
        } else {
            var player = gamePlayer.getPlayer();
            var defaultNPC = guideService.getDefaultNPC();
            defaultNPC.addWhoCanView(player);
            defaultNPC.send(player);
        }
    }

}
