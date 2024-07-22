package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserRepository {

    ItemService itemService;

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
        if (user == null || stats == null) return;
        
        var userStats = user.getStats();
        for (var e : stats.entrySet())
            userStats.merge(e.getKey(), e.getValue() * multiplier, Double::sum);
    }

    public void changeItemAmount(User user, AbstractItem item, int amount) {
        var items = user.getItems();
        var contained = items.containsKey(item);

        items.merge(item, amount, Integer::sum);
        var itemAmount = items.get(item);
        if (itemAmount <= 0) items.remove(item);

        if (!(item instanceof InventoryItem) || user.getPlayer() == null) return;

        var outData = new AdvancedModTransfer().writeString(item.getName());
        if (itemAmount <= 0)
            outData.send("bss:remove_item", user);
        else if (!contained)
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
