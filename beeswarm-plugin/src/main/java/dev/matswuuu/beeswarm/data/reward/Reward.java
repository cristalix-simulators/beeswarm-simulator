package dev.matswuuu.beeswarm.data.reward;

import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Reward {

    Map<LeaderboardKey, Double> data = new HashMap<>();
    Map<String, Long> items = new HashMap<>();
    Collection<String> amulets = new HashSet<>();

    public Reward data(LeaderboardKey key, double value) {
        data.put(key, value);
        return this;
    }

    public Reward item(String itemName, long amount) {
        items.put(itemName, amount);
        return this;
    }

    public Reward amulets(String... amulets) {
        this.amulets.addAll(Arrays.asList(amulets));
        return this;
    }

}
