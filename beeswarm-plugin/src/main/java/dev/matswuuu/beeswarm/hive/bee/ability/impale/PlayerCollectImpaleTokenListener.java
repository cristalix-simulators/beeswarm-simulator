package dev.matswuuu.beeswarm.hive.bee.ability.impale;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerCollectImpaleTokenListener {

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Impale> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var damagePercent = token.getDamagePercent();
        var maxDamage = token.getMaxDamage();

        var targets = user.getTargetMobs();
        for (var target : targets) {
            var health = target.getHealth();
            target.setHealth((int) (health - Math.min(health * damagePercent, maxDamage)));
        }

        ModTransferManager.get().send(
                ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE, user, token.getName());
    }

}
