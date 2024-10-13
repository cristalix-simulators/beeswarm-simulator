package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.mob.UserAttackEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMob;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MCUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class MobAttackerTask implements Runnable {

    GamePlayerService gamePlayerService;
    PollenManager pollenManager;

    @Override
    public void run() {
        var current = System.currentTimeMillis();

        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var targetMobs = user.getTargetMobs();
            if (targetMobs.isEmpty()) continue;

            var playerLocation = user.getPlayer().getLocation();
            targetMobs.sort(Comparator.comparing(mob -> {
                var mobLocation = MCUtil.toLocation(mob.getEntity());
                return mobLocation.getWorld().equals(playerLocation.getWorld()) ?
                        mobLocation.distanceSquared(playerLocation) : Double.MAX_VALUE;
            }));

            var target = targetMobs.getFirst();
            if (target.getTimeCreated() > current - 3_000) continue;

            var stats = user.getStats();

            var total = 0D;
            var userBess = user.getBees();
            for (var bee : userBess) {
                if (bee == null || bee.getLevel() < target.getLevel()) continue;

                var beeType = bee.getBeeType();
                var additionalDamage = switch (beeType.getColor()) {
                    case COLORLESS -> Stats.BEE_COLORLESS_ATTACK;
                    case BLUE -> Stats.BEE_BLUE_ATTACK;
                    case RED -> Stats.BEE_RED_ATTACK;
                };

                total += (beeType.getDamage() * stats.get(additionalDamage) *
                        stats.get(Stats.BEE_ATTACK)) * (bee.isGifted() ? 1.5 : 1);
            }
            var totalDamage = (int) pollenManager.multiplyCritical(user, total);

            if (totalDamage == 0 && !userBess.isEmpty())
                ModTransferManager.get().send(ModTransferChannel.MOB_MISS, user, target.getEntity().id);

            var health = target.getHealth() - totalDamage;
            target.setHealth(health);
            new UserAttackEnemyMobEvent<>(user, target, totalDamage).callEvent();

            if (health <= 0) {
                if (target instanceof EventMob eventMob)
                    new EventMobDefeatedEvent<>(eventMob).callEvent();
                else
                    new UserDefeatEnemyMobEvent<>(user, target).callEvent();

                target.setHealth(target.getMaxHealth());
                target.getEntity().die();
                targetMobs.remove(target);
            }
        }
    }

}