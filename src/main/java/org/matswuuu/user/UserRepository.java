package org.matswuuu.user;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.item.ItemService;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.utils.AdvancedModTransfer;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class UserRepository implements Manager {

    ItemService itemService;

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
        if (user != null) user.setHoney(user.getHoney() + amount);
    }

    public void changePollenAmount(User user, double amount) {
        if (user != null) user.setPollen(user.getPollen() + amount);
    }

    public void changeStats(User user, Stats stat, double percent) {
        if (user != null) user.getStats().merge(stat, percent, Double::sum);
    }

    public void changeStats(User user, Map<Stats, Double> stats, double multiplier) {
        if (user == null) return;
        
        var userStats = user.getStats();
        for (var e : stats.entrySet())
            userStats.merge(e.getKey(), e.getValue() * multiplier, Double::sum);
    }

    public void changeItemAmount(User user, AbstractItem item, int amount) {
        var items = user.getItems();
        var contained = items.containsKey(item);

        items.merge(item, amount, Integer::sum);
        var itemAmount = items.get(item);

        if (!(item instanceof InventoryItem)) return;

        var outData = new AdvancedModTransfer().writeString(item.getName());
        if (itemAmount <= 0) {
            items.remove(item);
            outData.send("bss:remove_item", user);
        } else if (!contained)
            outData.writeInt(itemService.getIndex(item))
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
        changeItemAmount(user, itemService.getItem(itemName), amount);
    }

    public void changeItemAmount(User user, Map<String, Integer> map) {
        for (var e : map.entrySet())
            changeItemAmount(user, itemService.getItem(e.getKey()), e.getValue());
    }

    public void damage(User user, double damage) {
        var player = user.getPlayer();
        player.damage(damage - damage * user.getStats().get(Stats.DEFENSE));

        var vector = player.getLocation().toVector().multiply(-0.01);
        vector.setY(vector.getY() * -0.01);
        player.setVelocity(vector);
    }

}
