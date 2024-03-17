package org.matswuuu.item.craftable.usable.boostitem;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.Manager;
import org.matswuuu.effect.Effect;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.effect.EffectManager;
import org.matswuuu.effect.EffectTimer;
import org.matswuuu.events.item.PlayerActivateUsableItemEvent;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.core.tide.BukkitTideService;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BoostItemManager implements Listener, EffectManager {
    BeeSwarm beeSwarm;
    UserManager userManager;
    ItemManager itemManager;

    @Inject
    public BoostItemManager(BeeSwarm beeSwarm, UserManager userManager,
                            ItemManager itemManager) {
        this.beeSwarm = beeSwarm;
        this.userManager = userManager;
        this.itemManager = itemManager;

        new EffectTimer(userManager, this::remove)
                .runTaskTimer(beeSwarm, 0, 20);
    }

    @EventHandler
    public void onPlayerActivateUsableItem(PlayerActivateUsableItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof BoostItem boostItem)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        val effects = user.getEffects();

        val stop = boostItem.getStop();
        for (val i : stop) {
            val container = effects.get(i);
            if (container != null)
                remove(container, user);
        }

        List<BoostItem> boostItems = itemManager.getItems(BoostItem.class);
        for (val i : boostItems) {
            if (i.getStop().contains(item.getName()) &&
                    effects.containsKey(i.getName())) {
                Anime.killboardMessage(user.getPlayer(), "§cВы не можете применить предметы вместе!");
                return;
            }
        }

        execute(user, boostItem);
        userManager.removeItem(user, item, 1);
    }

    @Override
    public void execute(User user, Effect effect) {
        val effects = user.getEffects();
        val name = effect.getEffectName();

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

                stats.merge(k, v, Double::sum);
            }
        }

        return container;
    }

    @Override
    public void remove(EffectContainer container, User user) {
        val effect = container.getEffect();
        val stats = user.getStats();

        val entries = effect.getBuffs().entrySet();
        for (val e : entries) {
            val k = e.getKey();
            val v = e.getValue();

            stats.merge(k, -v, Double::sum);
        }

        val name = effect.getEffectName();
        val effects = user.getEffects();
        effects.remove(name);

        new ModTransfer()
                .writeString(name)
                .send("bss:remove_effect", user.getPlayer());
    }
}