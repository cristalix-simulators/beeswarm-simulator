package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.I18n;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutPopListener {

    SproutService sproutService;
    RewardService rewardService;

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
            var gamePlayer = GamePlayerUtil.getGamePlayer(player);

            var health = sprout.getHealth();
            var damage = (double) Math.min(collectedPollenMap.get(playerId), health);
            var damagePercent = String.format("%.0f", (damage / health * 100));
            MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT, I18N.BEESWARM_FIELD_SPROUT_DAMAGE_DONE,
                    Utils.formatNumber(damage), damagePercent);

            new UserCompleteTaskEvent(
                    GamePlayerUtil.getGamePlayer(player), QuestRequirement.DESTROY_SPROUT, 1).callEvent();

            if (!rewardedPlayers.containsKey(playerId)) {
                MessageUtil.sendMessage(gamePlayer, Palette.RED, I18N.BEESWARM_FIELD_SPROUT_NOT_REWARDED);
                continue;
            }

            var rewardPercent = rewardedPlayers.get(playerId);

            if (playerId.equals(sprout.getSummoner()) && rewardPercent < 1) {
                MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT, I18N.BEESWARM_FIELD_SPROUT_ADDITIONAL_REWARD);
            }

            rewardService.reward(gamePlayer,
                    I18n.of(I18N.BEESWARM_CHAT_REWARD_SPROUT_POP, I18NPattern.SPROUT_GENITIVE_PATTERN.formatted(sprout.getName())),
                    I18N.BEESWARM_ELEMENT_SCREEN_REWARD_RECEIVED_TITLE_SPROUT,
                    sprout.getReward());
        }
    }

}
