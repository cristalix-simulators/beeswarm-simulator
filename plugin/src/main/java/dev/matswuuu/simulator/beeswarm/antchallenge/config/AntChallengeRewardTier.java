package dev.matswuuu.simulator.beeswarm.antchallenge.config;

import dev.matswuuu.simulator.reward.HasRewards;
import dev.matswuuu.simulator.reward.config.Reward;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * The rewards of an ant challenge that ended with at least {@link #points}. Only the tier with the
 * most points the player reached pays out.
 */
@Data
public class AntChallengeRewardTier implements HasRewards {

    @Min(0)
    private int points;
    @NotNull
    private List<@Valid @NotNull Reward> rewards = new ArrayList<>();

    @Override
    public List<Reward> getRewards() {
        return rewards;
    }

}
