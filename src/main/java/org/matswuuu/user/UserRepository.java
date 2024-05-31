package org.matswuuu.user;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.invoice.UserDonateEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.utils.AdvancedModTransfer;

import java.util.List;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class UserRepository implements Manager {

    ItemManager itemManager;

    public List<? extends Player> getOnlinePlayers() {
        return Bukkit.getOnlinePlayers().stream()
                .filter(p -> p.getBungeePlayer() != null)
                .toList();
    }

    public List<User> getOnlineUsers() {
        return Bukkit.getOnlinePlayers().stream()
                .filter(p -> p.getBungeePlayer() != null)
                .map(p -> (User) p.getBungeePlayer())
                .toList();
    }

    public void changeHoneyAmount(User user, double amount) {
        user.setHoney(user.getHoney() + amount);
    }

    public void changePollenAmount(User user, double amount) {
        user.setPollen(user.getPollen() + amount);
    }

    public void changeStats(User user, Stats stat, double percent) {
        user.getStats().merge(stat, percent, Double::sum);
    }

    public void changeStats(User user, Map<Stats, Double> stats, double multiplier) {
        val userStats = user.getStats();
        for (val e : stats.entrySet())
            userStats.merge(e.getKey(), e.getValue() * multiplier, Double::sum);
    }

    public void changeItemAmount(User user, AbstractItem item, int amount) {
        val items = user.getItems();
        val contained = items.containsKey(item);

        items.merge(item, amount, Integer::sum);
        val itemAmount = items.get(item);

        val outData = new AdvancedModTransfer().writeString(item.getName());
        if (itemAmount <= 0) {
            items.remove(item);

            outData.send("bss:remove_item", user);
        } else if (!contained)
            outData.writeInt(itemManager.getIndex(item))
                    .writeString(item.getLocalizedName())
                    .writeString(item.getDescription())
                    .writeString(item.getClass().getSimpleName())
                    .writeBoolean(item instanceof UsableItem)
                    .writeBoolean(item instanceof RepeatableUsableItem)
                    .writeInt(items.get(item))
                    .send("bss:add_item", user);
        else
            outData.writeInt(itemAmount)
                    .send("bss:update_item", user);
    }

    public void changeItemAmount(User user, String itemName, int amount) {
        changeItemAmount(user, itemManager.getItem(itemName), amount);
    }

    public void damage(User user, double damage) {
        val player = user.getPlayer();
        player.damage(damage - damage * user.getStats().get(Stats.DEFENSE));

        val vector = player.getLocation().toVector().multiply(-0.01);
        vector.setY(vector.getY() * -0.01);
        player.setVelocity(vector);
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        val user = event.getUser();
        val name = event.getName();
        val amount = event.getAmount();

        switch (event.getCategory()) {
            case SUBSCRIPTION -> user.getSubscriptions().add(name);
            case GAME_CURRENCY -> {
                switch (name) {
                    case "honey" -> changeHoneyAmount(user, amount);
                }
            }
            case GAME_ITEM -> changeItemAmount(user, name, amount);
        }
    }

}
