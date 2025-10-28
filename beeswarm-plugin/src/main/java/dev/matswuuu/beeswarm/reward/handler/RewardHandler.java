package dev.matswuuu.beeswarm.reward.handler;

import dev.matswuuu.beeswarm.data.reward.GivenReward;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.user.data.User;
import net.md_5.bungee.api.chat.BaseComponent;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface RewardHandler<T extends AbstractReward> {

    boolean supports(AbstractReward reward);

    @NotNull
    Collection<GivenReward> rewardPlayer(User gamePlayer,
                                         Collection<T> rewards,
                                         double rewardMultiplier);

    @SuppressWarnings("unchecked")
    @NotNull
    default Collection<GivenReward> _rewardPlayer(User gamePlayer,
                                                 Collection<? extends AbstractReward> rewards,
                                                 double rewardMultiplier) {
        return rewardPlayer(gamePlayer, (Collection<T>) rewards, rewardMultiplier);
    }

    @NotNull
    Collection<BaseComponent> getMessage(Collection<GivenReward> rewards);

}
