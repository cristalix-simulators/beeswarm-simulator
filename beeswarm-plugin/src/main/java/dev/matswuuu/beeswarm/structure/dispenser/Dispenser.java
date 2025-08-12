package dev.matswuuu.beeswarm.structure.dispenser;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.reward.RewardType;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
import dev.matswuuu.beeswarm.structure.Structure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Dispenser extends Structure {

    Map<String, Long> items;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public Dispenser(String id, Location location,
                     Duration cooldown, Map<String, Long> items) {
        super("dispenser",
                id,
                I18N.BEESWARM_STRUCTURE_ANSWER_USE,
                location,
                cooldown.toMillis()
            );
        this.items = items;
    }

    public Collection<Reward> getRewards() {
        var rewards = new ArrayList<Reward>();
        for (var e : items.entrySet()) {
            var reward = new Reward();
            reward.setType(RewardType.ITEM);
            reward.setName(e.getKey());
            reward.setMin(e.getValue());
            reward.setMax(e.getValue());
            reward.setProbability(1);
            rewards.add(reward);
        }
        return rewards;
    }

}
