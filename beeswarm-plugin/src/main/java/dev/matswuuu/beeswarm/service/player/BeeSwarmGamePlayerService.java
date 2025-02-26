package dev.matswuuu.beeswarm.service.player;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmGamePlayerService {

    ItemService itemService;
    DescriptionService descriptionService;

    public void addLeaderboardData(User user, LeaderboardKey key, double value) {
        var leaderboardData = user.getLeaderboardData();
        leaderboardData.merge(key, value, Double::sum);
    }

    public void addPollen(User user, double pollen) {
        user.setPollen(user.getPollen() + pollen);
    }

    public void addHoney(User user, double honey) {
        user.setHoney(user.getHoney() + honey);
        addLeaderboardData(user, LeaderboardKey.HONEY, honey);

        if (honey > 0) {
            new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, honey).callEvent();
            addLeaderboardData(user, LeaderboardKey.TOTAL_HONEY, honey);
        }
    }

    public AbstractItem addItem(User user, AbstractItem item, long amount) {
        if (amount == 0) return item;

        var itemName = item.getName();
        var items = user.getItems();

        var itemAmount = item.getAmount() + amount;
        item.setAmount(itemAmount);

        if (item instanceof InventoryItem inventoryItem) {
            if (itemAmount <= 0) {
                ModTransferManager.get().send(ModTransferChannel.ITEM_REMOVE, user, itemName);
            } else if (!items.containsKey(itemName)) {
                ModTransferManager.get().send(ModTransferChannel.ITEM_ADD, user,
                        itemName,
                        item.getLocalizedName(),
                        item.getDescription(),
                        descriptionService.getListDescription(itemName),
                        inventoryItem.getCategory().name(),
                        item instanceof UsableItem,
                        item instanceof RepeatableUsableItem,
                        itemAmount
                );
            } else {
                ModTransferManager.get().send(ModTransferChannel.ITEM_UPDATE, user, itemName, itemAmount);
            }
        }

        if (itemAmount <= 0) items.remove(itemName);
        else items.put(itemName, item);

        return item;
    }

    public AbstractItem addItem(User user, String itemName, long amount) {
        var item = itemService.getItem(user, itemName);
        return addItem(user, item, amount);
    }

    public Map<AbstractItem, Long> addItems(User user, Map<String, Long> items) {
        var map = new HashMap<AbstractItem, Long>();
        for (var e : items.entrySet()) {
            var itemName = e.getKey();
            var amount = e.getValue();
            var item = addItem(user, itemName, amount);
            map.put(item, amount);
        }

        return map;
    }

}
