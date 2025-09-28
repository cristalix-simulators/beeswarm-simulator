package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeHiveHandler;
//import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.common.world.collision.data.CollisionState;
import gg.cristalix.wada.component.zone.data.Zone;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveManager {

    GameWorldService gameWorldService;
//    GuideService guideService;
    BeeEntityController beeEntityController;
    Wada wada;

    @PostConstruct
    public void init() {
        var location = gameWorldService.getUniquePointLocation("hiveconvert");
        var zone = Zone.builder()
                .size(4.75)
                .height(3)
                .color(new Color("#baa332"))
                .location(location.add(0.5, 0, 0.5))
                .onPlayerCollision((player, state, _) -> onCollisionStateChange(player, state == CollisionState.JOIN))
                .build();
        wada.getZoneManager().add(zone);
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        var player = event.getPlayer();
        onCollisionStateChange(player, false);
    }

    private void onCollisionStateChange(Player player, boolean state) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);

//        if (gamePlayer.getGuideState().getIndex() == 0) {
//            guideService.progress(gamePlayer, 0, 1);
//        }

        if (state && gamePlayer.getPollen() < 1) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_POLLEN);
            return;
        } else if (!state) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_HIVE_STOPCONVERT);
        }

        var handler = beeEntityController.getHandler(BeeHiveHandler.class);
        handler.setConverting(gamePlayer.getId(), state);
    }

}
