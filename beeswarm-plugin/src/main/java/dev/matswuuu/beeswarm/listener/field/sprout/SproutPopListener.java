package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.beeswarm.field.sprout.SproutManager;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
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

    SproutManager sproutManager;

    @GenericEventHandler
    public void onSproutPop(SproutPopEvent event) {
        var sprout = event.getSprout();
        var field = event.getField();
        var rewards = sprout.getItems().stream()
                .filter(i -> i.color() == field.getFieldColor() || i.color() == Field.FieldColor.ANY)
                .toList();

        var rewardedPlayers = sproutManager.getRewardedPlayers(sprout);
        for (var playerId : sprout.getCollected().keySet()) {
            var player = Bukkit.getPlayer(playerId);
            if (player == null || !player.isOnline()) continue;

            if (!rewardedPlayers.containsKey(playerId)) {
                I18n.sendTranslatableMessage(player, I18N.BEESWARM_FIELD_SPROUT_NOT_REWARDED);
                continue;
            }

            if (playerId.equals(sprout.getSummoner())) {
                I18n.sendTranslatableMessage(player, I18N.BEESWARM_FIELD_SPROUT_ADDITIONAL_REWARD);
            }

            var receivedRewards = new HashMap<String, Long>();
            var rewardPercent = rewardedPlayers.get(playerId);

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
