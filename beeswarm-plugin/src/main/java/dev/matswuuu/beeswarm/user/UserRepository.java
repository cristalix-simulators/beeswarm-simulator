package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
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

    public AbstractItem changeItemAmount(User user, AbstractItem item, long amount) {
        if (amount == 0) return item;

        var itemName = item.getName();
        var items = user.getItems();
        var contained = items.containsKey(itemName);

        var itemAmount = item.getAmount() + amount;
        item.setAmount(itemAmount);

        if (itemAmount <= 0) items.remove(itemName);
        else items.put(itemName, item);

        if (item instanceof InventoryItem) {
            if (itemAmount <= 0)
                ModTransferManager.get().send(ModTransferChannel.ITEM_REMOVE, user, item.getName());
            else if (!contained)
                ModTransferManager.get().send(ModTransferChannel.ITEM_ADD, user,
                        item.getName(),
                        item.getLocalizedName(),
                        item.getInventoryLocalizedName(),
                        item.getDescription(),
                        item.getCharacteristics(),
                        item.getClass().getSimpleName(),
                        item instanceof UsableItem,
                        item instanceof RepeatableUsableItem,
                        itemAmount
                );
            else
                ModTransferManager.get().send(ModTransferChannel.ITEM_UPDATE, user, item.getName(), itemAmount);
        }

        return item;
    }

    public AbstractItem changeItemAmount(User user, String itemName, long amount) {
        return changeItemAmount(user, itemService.getItem(user, itemName), amount);
    }

    public void changeItemAmount(User user, Map<String, Long> items) {
        for (var e : items.entrySet())
            changeItemAmount(user, itemService.getItem(user, e.getKey()), e.getValue());
    }

    public void changeItemAmount(User user, Map<String, Long> items, int multiplier) {
        for (var e : items.entrySet())
            changeItemAmount(user, itemService.getItem(user, e.getKey()), e.getValue() * multiplier);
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
        if (user == null || stats == null) return;
        
        var userStats = user.getStats();
        for (var e : stats.entrySet())
            userStats.merge(e.getKey(), e.getValue() * multiplier, Double::sum);
    }

    public void damage(User user, double damage) {
        var player = user.getPlayer();
        player.damage(damage - damage * user.getStats().get(Stats.DEFENSE));

        var vector = player.getLocation().toVector().multiply(-0.01);
        vector.setY(vector.getY() * -0.01);
        player.setVelocity(vector);
    }

}
