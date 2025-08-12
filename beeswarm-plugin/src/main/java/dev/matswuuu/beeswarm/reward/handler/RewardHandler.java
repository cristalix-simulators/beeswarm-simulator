package dev.matswuuu.beeswarm.reward.handler;

import dev.matswuuu.beeswarm.reward.GivenReward;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
import dev.matswuuu.beeswarm.user.data.User;
import net.md_5.bungee.api.chat.BaseComponent;
import org.apache.commons.lang3.RandomUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface RewardHandler {

    default int randomizeAmount(Reward reward) {
        return RandomUtils.nextInt((int) reward.getMin(), (int) reward.getMax() + 1);
    }

    default double randomizeAmountDouble(Reward reward) {
        return RandomUtils.nextDouble(reward.getMin(), reward.getMax());
    }

    default boolean randomize(Reward reward) {
        return RandomUtils.nextDouble(0, 1) < reward.getProbability();
    }

    @NotNull
    Collection<GivenReward> rewardPlayer(User gamePlayer,
                                         Collection<Reward> rewards,
                                         double rewardMultiplier);

    @NotNull
    Collection<BaseComponent> getMessage(Collection<GivenReward> rewards);

}
