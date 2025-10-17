package dev.matswuuu.beeswarm.reward;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.ItemModifierReward;
import dev.matswuuu.beeswarm.data.reward.P13nReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import org.springframework.boot.jackson.JsonMixin;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "clazz", defaultImpl = Reward.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Reward.class, name = "default"),
        @JsonSubTypes.Type(value = P13nReward.class, name = "p13n"),
        @JsonSubTypes.Type(value = ItemModifierReward.class, name = "item-modifier")
})
@JsonMixin(AbstractReward.class)
public class RewardMixin {
}
