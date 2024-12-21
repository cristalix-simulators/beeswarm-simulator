package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutPopListener {

    Wada wada;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onSproutRemove(SproutRemoveEvent event) {
        var sprout = event.getSprout();
        sprout.getConstruction().getBlocks().forEach(b -> b.setType(Material.AIR));
        wada.getWorldTextModule().removeTextGlobal(sprout.getWorldText());
    }

    private Map<UUID, Double> getRewardedPlayers(Sprout sprout) {
        var required = sprout.getRequired();

        Map<UUID, Double> map = new HashMap<>();
        for (var e : sprout.getCollected().entrySet()) {
            var rewardPercent = e.getValue() / (double) required;
            map.put(e.getKey(), Math.min(rewardPercent, 0.9));
        }

        map = map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit((long) Math.ceil(map.size() * 0.4))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        var summoner = sprout.getSummoner();
        if (summoner != null) map.merge(summoner, 0.1, Double::sum);

        return map;
    }

    @GenericEventHandler
    public void onSproutPop(SproutPopEvent event) {
        var sprout = event.getSprout();
        var field = event.getField();
        var rewards = sprout.getItems().stream()
                .filter(i -> i.color() == field.getFieldColor() || i.color() == Field.FieldColor.ANY)
                .toList();

        var rewardedPlayers = getRewardedPlayers(sprout).entrySet();
        for (var e : rewardedPlayers) {
            var player = Bukkit.getPlayer(e.getKey());
            if (player == null || !player.isOnline()) continue;

            var receivedRewards = new HashMap<String, Long>();
            var rewardPercent = e.getValue();

            for (var reward : rewards) {
                var min = reward.min();
                var max = reward.max();
                var amount = min >= max ? max : RandomUtils.nextLong(min, max);
                amount = (int) (amount * rewardPercent) + 1;

                receivedRewards.put(reward.itemName(), amount);
            }

            new RewardUserEvent(UserUtil.getUser(player), I18N.BEESWARM_SPROUT_GOT_REWARD)
                    .setItems(receivedRewards)
                    .callEvent();
        }
    }

}
