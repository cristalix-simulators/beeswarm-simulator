package dev.matswuuu.beeswarm.reward.handler;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.reward.GivenReward;
import dev.matswuuu.beeswarm.reward.RewardType;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.stat.data.PercentageStat;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatRewardHandler implements RewardHandler {

    private static final DecimalFormat FORMAT = new DecimalFormat("#,###.##");

    StatService statService;

    @Override
    public @NotNull Collection<GivenReward> rewardPlayer(User gamePlayer, Collection<Reward> rewards) {
        var statMap = gamePlayer.getStatMap();

        var givenRewards = new ArrayList<GivenReward>();
        for (var reward : rewards) {
            if (reward.getType() != RewardType.STAT) continue;
            if (!randomize(reward)) continue;

            var statName = reward.getName();
            var value = randomizeAmount(reward);
            statMap.putConstant(statName, value);

            givenRewards.add(new GivenReward(statName, value));
        }
        return givenRewards;
    }

    @Override
    public @NotNull Collection<BaseComponent> getMessage(Collection<GivenReward> rewards) {
        var components = new ArrayList<BaseComponent>();
        for (var reward : rewards) {
            var honey = reward.getAmount();
            var i18n = I18n.of(I18N.BEESWARM_UTIL_REWARD_HONEY, Utils.formatNumber(honey));
            components.add(new TranslatableComponent(i18n));

            var statName = reward.getName();
            var value = reward.getAmount();
            var stat = statService.getStat(statName, value);
            var formatted = stat instanceof PercentageStat ?
                    FORMAT.format(value * 100) : FORMAT.format(value);
            components.add(new TranslatableComponent(I18n.of(
                    I18N.BEESWARM_UTIL_REWARD_STAT, stat.getLocalizedName(), formatted)));
        }
        return components;
    }

}
