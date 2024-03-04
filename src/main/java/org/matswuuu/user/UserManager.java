package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Manager;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Manager
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class UserManager {
    private final ItemManager itemManager;
    private final Map<UUID, User> users = new HashMap<>();

    public User createUser(Player player) {
        val uuid = player.getUniqueId();
        val user = new User(uuid);

        users.put(uuid, user);
        return user;
    }

    public User getUser(Player player) {
        return users.get(player.getUniqueId());
    }

    public void openInventory(Player player, ModTransfer data) {
        val user = getUser(player);

        val outData = new ModTransfer();
        user.getItems().forEach((item, amount) -> {
//            if (!(item instanceof ShopItem)) {
//                outData.writeString(item.getTexture())
//                        .writeString(Utils.format(amount))
//                        .writeString(item.getName())
//                        .writeString(item.getDescription())
//                        .writeBoolean(item instanceof UsableItem);
//            }
        });

        outData.send("beeswarm:inventory", player);
    }

    public void inventoryUse(Player player, ModTransfer data) {
        val user = getUser(player);
        val texture = data.readString();
        val item = (UsableItem) itemManager.getItem(texture);

        item.use(item, user);
    }

    public void addPollen(User user, FlowerBlock fb, double collected) {
        Stats pMultiplier;
//        Stats pInstant = switch (fb.getColor()) {
//            case RED -> {
//                pMultiplier = Stats.RED_POLLEN;
//                yield Stats.INSTANT_RED_CONVERSION;
//            }
//            case BLUE -> {
//                pMultiplier = Stats.BLUE_POLLEN;
//                yield Stats.INSTANT_BLUE_CONVERSION;
//            }
//            case WHITE -> {
//                pMultiplier = Stats.WHITE_POLLEN;
//                yield Stats.INSTANT_WHITE_CONVERSION;
//            }
//        };
//
//        val pollen = user.getPollen();
//        var honey = user.getHoney();
//        val capacity = user.getCapacity();
//        val stats = user.getStats();
//
//        var all = (collected + fb.getValue() * stats.get(pMultiplier)) * stats.get(Stats.POLLEN);
//
//        all += all * fb.getBoostPercent();
//        if (fb.getGoo() != 0) honey += all * 0.4;
//
//        if (pollen + all > capacity) {
//            user.setCapacity(pollen);
//            Anime.killboardMessage(user.getPlayer(), "§cРюкзак полный!");
//            return;
//        }
//
//        var h = all * stats.get(pInstant);
//        honey += h;
//
//        all -= h;
//        h = all * stats.get(Stats.INSTANT_CONVERSION);
//
//        user.setHoney(honey + h);
//        user.setPollen(pollen + all - h);
    }

    public void addItem(Player player, AbstractItem item, int amount) {
        addItem(getUser(player), item, amount);
    }

    public void addItem(User user, AbstractItem item, int amount) {
        val items = user.getItems();

        items.merge(item, amount, Integer::sum);
    }

    public void removeItem(Player player, AbstractItem item, int amount) {
        removeItem(getUser(player), item, amount);
    }

    public void removeItem(User user, AbstractItem item, int amount) {
        val items = user.getItems();

        items.merge(item, -amount, Integer::sum);
        if (items.get(item) <= 0) items.remove(item);
    }

    @RepeatingTask(period = 20)
    public class OverlayUpdater extends BukkitRunnable {
        @Override
        public void run() {
            users.values().forEach(u -> {
                val player = u.getPlayer();

                new ModTransfer()
                        .writeString(Utils.format(u.getHoney()))
                        .send("bss:update_honey", player);

                new ModTransfer()
                        .writeDouble(u.getPollen() / u.getCapacity())
                        .writeString(Utils.format(u.getPollen()))
                        .writeString(Utils.format(u.getCapacity()))
                        .send("beeswarm:update_pollen", player);

                // todo: remove
                StringBuilder stat = new StringBuilder();
                for (val entry : u.getStats().entrySet()) {
                    stat.append(entry.getKey().getName()).append(" §c").append(entry.getValue()).append("\n");
                }

                new ModTransfer()
                        .writeString(stat.toString())
                        .send("beeswarm:update_stats", player);
            });
        }
    }
}
