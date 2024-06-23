package org.matswuuu.hive.bee;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.mob.EventMobDefeatedEvent;
import org.matswuuu.event.mob.UserAttackEnemyMobEvent;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.mob.enemymob.areamob.event.EventMob;
import org.matswuuu.user.Stats;
import org.matswuuu.user.UserService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@RepeatingTask(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class MobAttackerManager extends BukkitRunnable {

    UserRepository userRepository;
    UserService userService;

    @Override
    public void run() {
        for (var user : userRepository.getOnlineUsers()) {
            var targetMobs = user.getTargetMobs();
            if (targetMobs.isEmpty()) continue;

            var stats = user.getStats();

            var total = 0d;
            for (var bee : user.getBees().values()) {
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

            new UserAttackEnemyMobEvent(user, target, totalDamage).callEvent();

            new AdvancedModTransfer()
                    .writeUUID(target.getUuid())
                    .writeInt(health)
                    .send("bss:upd_mob_health", user);

            if (health <= 0) {
                if (target instanceof EventMob eventMob)
                    new EventMobDefeatedEvent(eventMob).callEvent();
                else
                    new UserDefeatEnemyMobEvent(user, target).callEvent();

                target.setHealth(target.getMaxHealth());
                targetMobs.remove(target);
            }
        }
    }

}