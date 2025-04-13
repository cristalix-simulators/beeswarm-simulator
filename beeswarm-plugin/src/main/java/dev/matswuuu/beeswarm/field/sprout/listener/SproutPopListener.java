package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bear.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutPopListener {

    SproutService sproutService;

    @GenericEventHandler
    public void onSproutPop(SproutPopEvent event) {
        var sprout = event.getSprout();

        var rewardedPlayers = sproutService.getRewardedPlayers(sprout);
        log.info("Reward players for {} (summoner: {}) {}",
                sprout.getName(), sprout.getSummoner(), rewardedPlayers);

        var collectedPollenMap = sprout.getCollectedPollenMap();
        for (var playerId : collectedPollenMap.keySet()) {
            var player = Bukkit.getPlayer(playerId);
            if (player == null || !player.isOnline()) continue;

            var health = sprout.getHealth();
            var damage = (double) Math.min(collectedPollenMap.get(playerId), health);
            var damagePercent = String.format("%.0f", (damage / health * 100));
            I18n.sendTranslatableMessage(player, I18N.BEESWARM_FIELD_SPROUT_DAMAGE_DONE,
                    Utils.formatNumber(damage), damagePercent);

            new UserCompleteTaskEvent(
                    GamePlayerUtil.getGamePlayer(player), QuestRequirement.DESTROY_SPROUT, 1).callEvent();

            if (!rewardedPlayers.containsKey(playerId)) {
                I18n.sendTranslatableMessage(player, I18N.BEESWARM_FIELD_SPROUT_NOT_REWARDED);
                continue;
            }

            var receivedRewards = new HashMap<String, Long>();
            var rewardPercent = rewardedPlayers.get(playerId);

            if (playerId.equals(sprout.getSummoner()) && rewardPercent < 1) {
                I18n.sendTranslatableMessage(player, I18N.BEESWARM_FIELD_SPROUT_ADDITIONAL_REWARD);
            }

            for (var reward : sprout.getReward()) {
                if (RandomUtils.nextDouble(0, 1) > reward.probability()) continue;

                var min = reward.min();
                var max = reward.max();
                var amount = (long) (max * rewardPercent);
                receivedRewards.put(reward.itemName(), Math.max(min, amount));
            }

            new RewardUserEvent(GamePlayerUtil.getGamePlayer(player), I18N.BEESWARM_SPROUT_GOT_REWARD)
                    .setItems(receivedRewards)
                    .callEvent();

            ModTransferManager.get().send(MessageChannel.REWARD_SCREEN_OPEN, player,
                    I18N.BEESWARM_ELEMENT_SCREEN_REWARD_RECEIVED_TITLE_SPROUT,
                    0L,
                    receivedRewards
            );
        }
    }

}
