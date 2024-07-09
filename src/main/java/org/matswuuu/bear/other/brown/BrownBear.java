package org.matswuuu.bear.other.brown;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.bear.AbstractBear;
import org.matswuuu.utils.Pair;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BrownBear extends AbstractBear {

    Map<Integer, Pair<String, Integer>> rewards;
    List<BrownBearPattern> patterns;

    public BrownBear(String name, String localizedName, Set<BrownBearQuestReward> rewards,
                     List<BrownBearPattern> patterns) {
        super(name, localizedName);
        this.rewards = rewards.stream()
                .collect(Collectors.toMap(BrownBearQuestReward::getQuestNumber,
                        v -> new Pair<>(v.getItem(), v.getAmount())));
        this.patterns = patterns;
    }

}
