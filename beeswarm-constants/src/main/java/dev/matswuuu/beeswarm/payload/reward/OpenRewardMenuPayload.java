package dev.matswuuu.beeswarm.payload.reward;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.reward.GivenReward;
import lombok.Value;

import java.util.List;

@Value
public class OpenRewardMenuPayload {

    String title;
    List<GivenReward> rewards;

}
