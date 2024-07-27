package dev.matswuuu.beeswarm.hive.bee.ability.impale;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerCollectImpaleTokenListener implements Listener {

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Impale> event) {
        var user = event.getGamePlayer();
        var targets = user.getTargetMobs();
        for (var target : targets) {
            var health = (int) (target.getHealth() * 0.95);
            target.setHealth(Math.min(health, 7_500));
        }

        ModTransferManager.get().send("bss:impale", user);
    }

}
