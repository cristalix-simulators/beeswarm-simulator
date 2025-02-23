package dev.matswuuu.beeswarm.listener.bee.ability.vicious;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.vicious.Impale;
import dev.matswuuu.beeswarm.hive.bee.ability.vicious.ShootingSpike;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.MobEffect;
import net.minecraft.server.v1_12_R1.MobEffectList;
import net.minecraft.server.v1_12_R1.MobEffects;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;

@Component
public class GamePlayerCollectShootingSpikeTokenListener {

    private void hit(ShootingSpike token, EnemyMob mob) {
        var min = token.getMinDamage();
        var max = token.getMaxDamage();
        var damage = RandomUtils.nextInt(min, max);
        mob.setHealth(mob.getHealth() - damage);

        var effect = new MobEffect(
                MobEffects.SLOWER_MOVEMENT,
                token.getSlowDuration() * 20,
                1,
                false,
                true
        );
        mob.getEntity().addEffect(effect);
    }

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<ShootingSpike> event) {
        var gamePlayer = event.getGamePlayer();
        var targetMobs = gamePlayer.getTargetMobs();
        var token = event.getToken();
        var tokenPosition = token.getLocation().toVector();

        var bees = gamePlayer.getBees();
        var bee = bees.getUniqueBee("vicious");
        var spikes = token.getSpikes(bee.getLevel());
        var radius = token.getRadius();

        var directions = new HashSet<Vector>();
        var step = 360 / spikes;
        var startAngle = RandomUtils.nextInt(0, 360);

        for (var angle = startAngle; angle < 360 + startAngle; angle += step) {
            var radians = Math.toRadians(angle);
            var x = radius * Math.cos(radians);
            var z = radius * Math.sin(radians);
            var direction = new Vector(x, 0, z).normalize();
            directions.add(direction);

            for (var targetMob : targetMobs) {
                var mobPosition = targetMob.getLocation().toVector();
                var toMob = mobPosition.clone().subtract(tokenPosition);
                var projection = toMob.dot(direction);
                if (projection < 0 || projection > radius) continue;

                var closestPoint = tokenPosition.clone()
                        .add(direction.clone().multiply(projection));

                var bondingBox = targetMob.getEntity().getBoundingBox();
                var hitBoxSize = bondingBox.a - bondingBox.d;
                if (closestPoint.distanceSquared(mobPosition) <= (hitBoxSize * hitBoxSize)) {
                    hit(token, targetMob);
                    break;
                }
            }
        }

        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE, gamePlayer,
                token.getName(),
                tokenPosition,
                directions
        );
    }

}
