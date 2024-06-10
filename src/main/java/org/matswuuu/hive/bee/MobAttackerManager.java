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
import org.matswuuu.user.UserManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.RepeatingTask;

@RepeatingTask(period = 20)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class MobAttackerManager extends BukkitRunnable implements Manager {

    UserRepository userRepository;
    UserManager userManager;

    @Override
    public void run() {
        for (val user : userRepository.getOnlineUsers()) {
            val targetMobs = user.getTargetMobs();
            if (targetMobs.isEmpty()) continue;

            val stats = user.getStats();

            var total = 0d;
            for (val bee : user.getBees().values()) {
                if (bee == null) continue;

                val additionalDamage = switch (bee.getColor()) {
                    case COLORLESS -> Stats.BEE_COLORLESS_ATTACK;
                    case BLUE -> Stats.BEE_BLUE_ATTACK;
                    case RED -> Stats.BEE_RED_ATTACK;
                };

                total += (bee.getDamage() * stats.get(additionalDamage) *
                        stats.get(Stats.BEE_ATTACK)) * (bee.isGifted() ? 1.5 : 1);
            }
            var totalDamage = (int) userManager.multiplyCritical(user, total);

            val target = targetMobs.getFirst();
            val health = target.getHealth() - totalDamage;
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