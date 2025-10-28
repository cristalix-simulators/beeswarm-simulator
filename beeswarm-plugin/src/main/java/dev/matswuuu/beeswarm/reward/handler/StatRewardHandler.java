package dev.matswuuu.beeswarm.reward.handler;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.reward.GivenReward;
import dev.matswuuu.beeswarm.data.reward.RewardType;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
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
public class StatRewardHandler implements RewardHandler<Reward> {

    private static final DecimalFormat FORMAT = new DecimalFormat("#,###.##");

    StatService statService;

    @Override
    public boolean supports(AbstractReward reward) {
        return reward instanceof Reward;
    }

    @Override
    public @NotNull Collection<GivenReward> rewardPlayer(User gamePlayer,
                                                         Collection<Reward> rewards,
                                                         double rewardMultiplier) {
        var statMap = gamePlayer.getStatMap();

        var givenRewards = new ArrayList<GivenReward>();
        for (var reward : rewards) {
            if (reward.getType() != RewardType.STAT) continue;
            if (!reward.randomize()) continue;

            var statName = reward.getName();
            var value = (float) reward.randomizeAmount();
            var stat = statMap.putConstant(statName, value);

            givenRewards.add(new GivenReward(statName, value, stat));
        }
        return givenRewards;
    }

    @Override
    public @NotNull Collection<BaseComponent> getMessage(Collection<GivenReward> rewards) {
        var components = new ArrayList<BaseComponent>();
        for (var reward : rewards) {
            var statName = reward.getName();
            var value = reward.getAmount();
            var stat = statService.getStat(statName, (float) value);
            var formatted = stat instanceof PercentageStat ?
                    FORMAT.format(value * 100) : FORMAT.format(value);
            components.add(new TranslatableComponent(I18n.of(
                    I18N.BEESWARM_UTIL_REWARD_STAT, stat.getLocalizedName(), formatted)));
        }
        return components;
    }

}
