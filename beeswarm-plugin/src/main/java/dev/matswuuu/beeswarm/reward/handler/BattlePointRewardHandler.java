package dev.matswuuu.beeswarm.reward.handler;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.reward.GivenReward;
import dev.matswuuu.beeswarm.data.reward.RewardType;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.Humanizer;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BattlePointRewardHandler implements RewardHandler<Reward> {

    BeeSwarmGamePlayerService playerService;

    @Override
    public boolean supports(AbstractReward reward) {
        return reward instanceof Reward;
    }

    @Override
    public @NotNull Collection<GivenReward> rewardPlayer(User gamePlayer,
                                                         Collection<Reward> rewards,
                                                         double rewardMultiplier) {
        var givenRewards = new ArrayList<GivenReward>();
        for (var reward : rewards) {
            if (reward.getType() != RewardType.LEADERBOARD_DATA) continue;
            if (!reward.randomize()) continue;

            var rewardName = reward.getName();
            var key = LeaderboardKey.valueOf(rewardName);
            if (key != LeaderboardKey.BATTLE_POINTS) continue;

            var battlePoints = reward.randomizeAmount();
            var currency = playerService.addBattlePoints(gamePlayer, battlePoints);
            givenRewards.add(new GivenReward(rewardName, battlePoints, currency));
        }
        return givenRewards;
    }

    @Override
    public @NotNull Collection<BaseComponent> getMessage(Collection<GivenReward> rewards) {
        var components = new ArrayList<BaseComponent>();
        for (var reward : rewards) {
            var battlePoints = reward.getAmount();
            var localizationKey = Humanizer.of((int) battlePoints)
                    .key1(I18N.BEESWARM_UTIL_REWARD_BATTLE_POINT_X1)
                    .key2(I18N.BEESWARM_UTIL_REWARD_BATTLE_POINT_X2)
                    .key3(I18N.BEESWARM_UTIL_REWARD_BATTLE_POINT_X5)
                    .get();
            var component = new TranslatableComponent(
                    I18n.of(localizationKey, Utils.formatNumber(battlePoints)));
            components.add(new TranslatableComponent(component));
        }
        return components;
    }

}
