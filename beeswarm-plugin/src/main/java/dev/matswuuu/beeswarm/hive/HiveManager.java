package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.game.world.GameWorldService;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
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
    UserDataService userDataService;

    @PostConstruct
    public void init() {
        var location = gameWorldService.getUniquePointLocation("hiveconvert");
        var zone = QuadZone.builder()
                .size(4.75)
                .color(new Color("#baa332"))
                .location(location.add(0.5, 0, 0.5))
                .onCollisionStateChange(this::collisionStateChange)
                .build();
        Wada.get().getZoneManager().addZone(zone);
    }

    private void collisionStateChange(Player player, boolean state) {
        var user = userDataService.getUser(player);

        if (state && user.getPollen() == 0) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughtpollen");
            return;
        } else if (!state && user.isConverting()) {
            MessageUtil.sendMessage(user, "beeswarm.hive.stopconvert");
        }

        user.setConverting(state);
        new AdvancedModTransfer()
                .writeBoolean(state)
                .send("bss:convert", user);
    }

}
