package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.event.user.mob.enemy.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.BeeAttackEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.event.EventMob;
import dev.matswuuu.beeswarm.user.UserService;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class MobAttackerManager implements Runnable {

    GamePlayerService gamePlayerService;
    UserService userService;

    @Override
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var targetMobs = user.getTargetMobs();
            if (targetMobs.isEmpty()) continue;

            var stats = user.getStats();

            var total = 0D;
            for (var bee : user.getBees()) {
                if (bee == null) continue;
                var beeType = bee.getBeeType();
                var additionalDamage = switch (beeType.getColor()) {
                    case COLORLESS -> Stats.BEE_COLORLESS_ATTACK;
                    case BLUE -> Stats.BEE_BLUE_ATTACK;
                    case RED -> Stats.BEE_RED_ATTACK;
                };

                total += (beeType.getDamage() * stats.get(additionalDamage) *
                        stats.get(Stats.BEE_ATTACK)) * (bee.isGifted() ? 1.5 : 1);
            }
            var totalDamage = (int) userService.multiplyCritical(user, total);

            var target = targetMobs.getFirst();
            var health = target.getHealth() - totalDamage;
            target.setHealth(health);

            new BeeAttackEnemyMobEvent<>(user, target, totalDamage).callEvent();

            ModTransferManager.get().send("bss:upd_mob_health", user, target.getUuid(), health);

            if (health <= 0) {
                if (target instanceof EventMob eventMob)
                    new EventMobDefeatedEvent(eventMob).callEvent();
                else
                    new UserDefeatEnemyMobEvent<>(user, target).callEvent();

                target.setHealth(target.getMaxHealth());
                targetMobs.remove(target);
            }
        }
    }

}