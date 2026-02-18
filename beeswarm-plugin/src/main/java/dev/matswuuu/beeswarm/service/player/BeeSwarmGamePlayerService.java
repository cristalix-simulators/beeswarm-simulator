package dev.matswuuu.beeswarm.service.player;

import dev.matswuuu.BeeSwarmOpenStatService;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.Currency;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.statistic.StatisticService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Lazy)
public class BeeSwarmGamePlayerService {

    ItemService itemService;
    StatisticService statisticService;
    BeeSwarmOpenStatService openStatService;

    private long getItemAmount(User gamePlayer, Class<? extends AbstractItem> itemClass) {
        long total = 0;
        for (var item : gamePlayer.getItems().values()) {
            if (itemClass.isAssignableFrom(item.getClass())) {
                total += item.getAmount();
            }
        }
        return total;
    }

    public void addLeaderboardData(User user, LeaderboardKey key, double value) {
        var leaderboardData = user.getLeaderboardData();
        var v = leaderboardData.merge(key, value, Double::sum);

        var playerId = user.getId();
        statisticService.addStatistic(playerId, key.name(), value);
        openStatService.addStatistic(playerId, key.name().toLowerCase(), v);

        if (Set.of(LeaderboardKey.RED_POLLEN, LeaderboardKey.BLUE_POLLEN, LeaderboardKey.WHITE_POLLEN).contains(key)) {
            var pollen = leaderboardData.get(LeaderboardKey.RED_POLLEN) + leaderboardData.get(LeaderboardKey.WHITE_POLLEN) + leaderboardData.get(LeaderboardKey.BLUE_POLLEN);
            openStatService.addStatistic(playerId, "pollen", pollen);
        }
    }

    public Currency addPollen(User user, double pollen) {
        user.setPollen(user.getPollen() + pollen);
        return new Currency(LeaderboardKey.HONEY.name(), pollen);
    }

    public Currency addHoney(User user, double honey) {
        user.setHoney(user.getHoney() + honey);

        if (honey > 0) {
            new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, honey).callEvent();
            addLeaderboardData(user, LeaderboardKey.TOTAL_HONEY, honey);
        }
        return new Currency(LeaderboardKey.HONEY.name(), honey);
    }

    public Currency addBattlePoints(User gamePlayer, double battlePoints) {
        addLeaderboardData(gamePlayer, LeaderboardKey.BATTLE_POINTS, battlePoints);
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.ADD_BATTLEPOINT, battlePoints).callEvent();
        return new Currency(LeaderboardKey.BATTLE_POINTS.name(), battlePoints);
    }

    public AbstractItem addItem(User gamePlayer, AbstractItem item, long amount) {
        if (amount == 0) return item;

        var itemName = item.getName();
        var items = gamePlayer.getItems();

        var itemClass = item.getClass();
        var limit = itemService.getLimit(gamePlayer, itemClass);
        if (limit < Long.MAX_VALUE) {
            var total = getItemAmount(gamePlayer, itemClass);
            if (total + amount > limit) {
                var type = AbstractItem.getType(itemClass);
                var group = switch (type) {
                    case "amulet" -> I18N.BEESWARM_ITEM_LIMIT_AMULET;
                    case "stat-modifier" -> I18N.BEESWARM_ITEM_LIMIT_STAT_MODIFIER;
                    default -> throw new IllegalStateException("Unknown item type: " + type);
                };
                MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_ITEM_LIMIT_REACHED, group, limit);
                return item;
            }
        }

        var itemAmount = item.getAmount() + amount;
        item.setAmount(itemAmount);
        if (itemAmount <= 0) {
            items.remove(itemName);
        } else {
            items.put(itemName, item);
        }

        return item;
    }

    public AbstractItem addItem(User user, String itemName, long amount) {
        var item = itemService.getItem(user, itemName);
        return addItem(user, item, amount);
    }

    public Map<AbstractItem, Long> addItems(User user,
                                            Map<String, Long> items, long multiplier) {
        var map = new HashMap<AbstractItem, Long>();
        for (var e : items.entrySet()) {
            var itemName = e.getKey();
            var amount = e.getValue() * multiplier;
            var item = addItem(user, itemName, amount);
            map.put(item, amount);
        }

        return map;
    }

}
