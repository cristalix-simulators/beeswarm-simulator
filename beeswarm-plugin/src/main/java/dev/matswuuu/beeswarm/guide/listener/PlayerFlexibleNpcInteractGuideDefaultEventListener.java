package dev.matswuuu.beeswarm.guide.listener;

import dev.matswuuu.beeswarm.guide.Guide;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.guide.player.GuidePlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractGuideDefaultEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    GuideService guideService;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        var npc = event.getNpc();
        if (npc.getKey().equals(Guide.DEFAULT_NPC)) {
            var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
            guideService.askStartAgain(gamePlayer);
        }
    }

}
