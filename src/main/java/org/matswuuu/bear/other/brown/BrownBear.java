package org.matswuuu.bear.other.brown;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.bear.AbstractBear;
import org.matswuuu.utils.Pair;

import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BrownBear extends AbstractBear {

    Map<Integer, Pair<String, Integer>> rewards;
    List<BrownBearPattern> patterns;

    public BrownBear(String name, String localizedName, Map<Integer, Pair<String, Integer>> rewards,
                     List<BrownBearPattern> patterns) {
        super(name, localizedName);
        this.rewards = rewards;
        this.patterns = patterns;
    }

}
