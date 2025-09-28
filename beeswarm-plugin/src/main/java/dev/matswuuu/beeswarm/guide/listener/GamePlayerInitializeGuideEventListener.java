package dev.matswuuu.beeswarm.guide.listener;

import dev.matswuuu.beeswarm.guide.BeeSwarmGuideService;
import dev.matswuuu.beeswarm.guide.Guide;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.guide.GuideService;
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
    BeeSwarmGuideService beeSwarmGuideService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        if (guideService.isAvailable(gamePlayer, Guide.INTRODUCTION)) {
            guideService.startStage(gamePlayer, Guide.INTRODUCTION);
        } else if (guideService.hasSkippedGuide(gamePlayer)) {
            beeSwarmGuideService.showDefault(gamePlayer.getPlayer());
        }
    }

}
