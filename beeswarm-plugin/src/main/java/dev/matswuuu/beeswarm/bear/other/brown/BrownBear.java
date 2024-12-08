package dev.matswuuu.beeswarm.bear.other.brown;

import dev.matswuuu.beeswarm.bear.AbstractBear;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BrownBear extends AbstractBear {

    Map<Integer, Map.Entry<String, Long>> rewards;
    List<BrownBearPattern> patterns;

    public BrownBear(String name, String localizedName, Set<BrownBearQuestReward> rewards,
                     List<BrownBearPattern> patterns) {
        super(name, localizedName);
        this.rewards = rewards.stream()
                .collect(Collectors.toMap(BrownBearQuestReward::getQuestNumber,
                        v -> Map.entry(v.getItem(), v.getAmount())));
        this.patterns = patterns;
    }

    @Override
    public List<String> getQuestNames() {
        return List.of("brownQuest");
    }

}
