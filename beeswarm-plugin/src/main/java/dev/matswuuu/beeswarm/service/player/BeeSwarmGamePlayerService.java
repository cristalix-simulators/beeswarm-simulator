package dev.matswuuu.beeswarm.service.player;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.PlayerData;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.player.writer.PlayerDataWriter;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmGamePlayerService {

    ItemService itemService;
    Collection<PlayerDataWriter> playerDataWriters;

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

    public void addBattlePoints(User gamePlayer, double battlePoints) {
        addLeaderboardData(gamePlayer, LeaderboardKey.BATTLE_POINTS, battlePoints);
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.ADD_BATTLEPOINT, battlePoints).callEvent();
    }

    public AbstractItem addItem(User user, AbstractItem item, long amount) {
        if (amount == 0) return item;

        var itemName = item.getName();
        var items = user.getItems();

        var itemAmount = item.getAmount() + amount;
        item.setAmount(itemAmount);

        if (itemAmount <= 0) {
            ModTransferManager.get().send(MessageChannel.ITEM_REMOVE, user, itemName);
        } else if (!items.containsKey(itemName)) {
            ModTransferManager.get().send(MessageChannel.ITEM_ADD, user, item);
        } else {
            ModTransferManager.get().send(MessageChannel.ITEM_UPDATE, user, itemName, itemAmount);
        }

        if (itemAmount <= 0) items.remove(itemName);
        else items.put(itemName, item);

        return item;
    }

    public AbstractItem addItem(User user, String itemName, long amount) {
        var item = itemService.getItem(user, itemName);
        return addItem(user, item, amount);
    }

    public Map<AbstractItem, Long> addItems(User user,
                                            Map<String, Long> items, int multiplier) {
        var map = new HashMap<AbstractItem, Long>();
        for (var e : items.entrySet()) {
            var itemName = e.getKey();
            var amount = e.getValue() * multiplier;
            var item = addItem(user, itemName, amount);
            map.put(item, amount);
        }

        return map;
    }

    public Map<AbstractItem, Long> addItems(User user, Map<String, Long> items) {
        return addItems(user, items, 1);
    }

    public void updatePlayerData(User gamePlayer, byte... data) {
        var buffer = new AdvancedByteBuf()
                .writeUUID(gamePlayer.getId());
        for (var id : data) {
            for (var writer : playerDataWriters) {
                if (writer.getId() == id) {
                    buffer.writeByte(id);
                    writer.write(gamePlayer, buffer);
                    break;
                }
            }
        }

        ModTransferManager.get().send(MessageChannel.PLAYER_DATA_LOAD, gamePlayer, buffer);
    }

}
