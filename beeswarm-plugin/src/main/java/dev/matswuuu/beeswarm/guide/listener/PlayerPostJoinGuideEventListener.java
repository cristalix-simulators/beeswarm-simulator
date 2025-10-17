package dev.matswuuu.beeswarm.guide.listener;

import dev.matswuuu.beeswarm.guide.BeeSwarmGuideService;
import dev.matswuuu.beeswarm.guide.Guide;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerPostJoinGuideEventListener
        implements BukkitEventListener<PlayerPostJoinEvent> {

    GuideService guideService;
    BeeSwarmGuideService beeSwarmGuideService;

    @Override
    public void onEvent(PlayerPostJoinEvent event) {
        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        if (guideService.isAvailable(gamePlayer, Guide.INTRODUCTION)) {
            guideService.startStage(gamePlayer, Guide.INTRODUCTION);
        } else if (guideService.hasSkippedGuide(gamePlayer)) {
            beeSwarmGuideService.showDefault(player);
        }
    }

}
