package dev.matswuuu.beeswarm.handler.reward;

import dev.matswuuu.beeswarm.reward.Reward;
import dev.matswuuu.beeswarm.user.data.User;
import net.md_5.bungee.api.chat.BaseComponent;
import org.apache.commons.lang3.RandomUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface RewardHandler {

    default int randomizeAmount(Reward reward) {
        return RandomUtils.nextInt(reward.getMin(), reward.getMax());
    }

    default boolean randomize(Reward reward) {
        return RandomUtils.nextDouble(0, 1) < reward.getProbability();
    }

    @NotNull
    Collection<BaseComponent> handle(User gamePlayer, Collection<Reward> rewards);

}
