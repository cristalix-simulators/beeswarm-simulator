package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.QuadZone;
import ru.cristalix.wada.util.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HiveManager {

    GameWorldService gameWorldService;
    Wada wada;

    @PostConstruct
    public void init() {
        var location = gameWorldService.getUniquePointLocation("hiveconvert");
        var zone = QuadZone.builder()
                .size(4.75)
                .color(new Color("#baa332"))
                .location(location.add(0.5, 0, 0.5))
                .onCollisionStateChange(this::collisionStateChange)
                .build();
        wada.getZoneManager().addZone(zone);
    }

    private void collisionStateChange(Player player, boolean state) {
        var user = UserUtil.getUser(player);

        if (state && user.getPollen() == 0) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughtpollen");
            return;
        } else if (!state && user.isConverting()) {
            MessageUtil.sendMessage(user, "beeswarm.hive.stopconvert");
        }

        user.setConverting(state);
        ModTransferManager.get().send(ModTransferChannel.HIVE_CONVERT, user, state);
    }

}
