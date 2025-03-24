package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeHiveHandler;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.QuadZone;
import ru.cristalix.wada.util.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveManager {

    GameWorldService gameWorldService;
    BeeEntityController beeEntityController;
    Wada wada;

    @PostConstruct
    public void init() {
        var location = gameWorldService.getUniquePointLocation("hiveconvert");
        var zone = QuadZone.builder()
                .size(4.75)
                .color(new Color("#baa332"))
                .location(location.add(0.5, 0, 0.5))
                .onCollisionStateChange(this::onCollisionStateChange)
                .build();
        wada.getZoneManager().addZone(zone);
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        var player = event.getPlayer();
        onCollisionStateChange(player, false);
    }

    private void onCollisionStateChange(Player player, boolean state) {
        var user = GamePlayerUtil.getGamePlayer(player);

        if (state && user.getPollen() < 1) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_POLLEN);
            return;
        } else if (!state && user.isConverting()) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_HIVE_STOPCONVERT);
        }

        user.setConverting(state);
        var handler = beeEntityController.getHandler(BeeHiveHandler.class);
        handler.setConverting(player.getUniqueId(), state);
        ModTransferManager.get().send(ModTransferChannel.HIVE_CONVERT, user, state);
    }

}
