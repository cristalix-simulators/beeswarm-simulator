package org.matswuuu.effect;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.Manager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class EffectManagerImpl implements EffectManager {
    UserManager userManager;

    @Inject
    public EffectManagerImpl(UserManager userManager) {
        this.userManager = userManager;

        new Timer().runTaskTimer(BeeSwarm.instance, 0, 20);
    }

    @Override
    public void execute(User user, Effect effect) {
        val effects = user.getEffects();
        val name = effect.getName();

        effects.computeIfPresent(name, (k, v) -> update(v, user));
        effects.computeIfAbsent(name, k -> update(new EffectContainer(effect), user));

        val amount = effects.get(name).getAmount();
        val duration = effect.getDuration();

        new ModTransfer()
                .writeString(name)
                .writeString(name)
                .writeInt(amount)
                .writeDouble(duration)
                .send("bss:add_effect", user.getPlayer());
    }

    @Override
    public EffectContainer update(EffectContainer container, User user) {
        val effect = container.getEffect();
        container.setTime(System.currentTimeMillis());

        val amount = container.getAmount();
        if (amount < effect.getMax()) {
            container.setAmount(amount + 1);

            val stats = user.getStats();
            val entries = effect.getBuffs().entrySet();
            for (val e : entries) {
                val k = e.getKey();
                val v = e.getValue();

                stats.replace(k, stats.get(k) + v);
            }
        }

        return container;
    }

    @Override
    public void remove(User user, Effect effect) {
        val stats = user.getStats();
        val entries = effect.getBuffs().entrySet();
        for (val e : entries) {
            val k = e.getKey();
            val v = e.getValue();

            stats.replace(k, stats.get(k) - v);
        }

        val name = effect.getName();
        val effects = user.getEffects();
        effects.remove(name);

        new ModTransfer()
                .writeString(name)
                .send("bss:remove_effect", user.getPlayer());
    }

    public class Timer extends BukkitRunnable {
        @Override
        public void run() {
            val users = userManager.getUsers().values();

            for (val u : users) {
                val effects = u.getEffects().values();

                for (val e : effects) {
                    val effect = e.getEffect();

                    val current = System.currentTimeMillis();
                    if (e.getTime() < current - effect.getDuration() * 1_000L)
                        u.getEffects().remove(effect.getName());
                }
            }
        }
    }
}
