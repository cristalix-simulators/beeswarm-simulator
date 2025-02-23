package dev.matswuuu.beeswarm.listener.bee.ability.vicious;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.handler.bee.ServerBeeAttackHandler;
import dev.matswuuu.beeswarm.hive.bee.ability.vicious.Impale;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectImpaleTokenListener {

    ServerBeeAttackHandler attackHandler;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Impale> event) {
        var gamePlayer = event.getGamePlayer();
        var target = attackHandler.getTarget(gamePlayer);
        if (target == null) return;

        var token = event.getToken();
        var bee = gamePlayer.getBees().getUniqueBee("vicious");
        var damagePercent = token.getDamagePercent(bee.getLevel());
        var min = token.getMinDamage();
        var max = token.getMaxDamage();

        var health = target.getHealth();
        var damage = (int) Math.max(min, Math.min(max, health * damagePercent));
        target.setHealth(health - damage);

        ModTransferManager.get().send(
                ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE, gamePlayer, token.getName());
    }

}
