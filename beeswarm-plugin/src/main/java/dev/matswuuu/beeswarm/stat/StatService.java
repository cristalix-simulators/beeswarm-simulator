package dev.matswuuu.beeswarm.stat;

import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.stat.configuration.StatConfiguration;
import dev.matswuuu.beeswarm.stat.provider.StatProvider;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatService {

    @Getter
    Map<String, Stat> registeredStatMap = new LinkedHashMap<>();
    StatConfiguration statConfiguration;
    Collection<StatProvider> providers;

    @PostConstruct
    public void init() {
        for (var creator : providers) {
            var stats = creator.getStats();
            stats.forEach(stat -> registeredStatMap.put(stat.getName(), stat));
        }
    }

    public Map<String, Float> getMinValues() {
        return statConfiguration.getDefaultValues();
    }

    public Map<String, Float> getMaxValues() {
        return statConfiguration.getMaxValues();
    }

    public String getLocalizedName(String statName) {
        return registeredStatMap.get(statName).getLocalizedName();
    }

    public Stat getStat(String name, float value) {
        var stat = registeredStatMap.get(name).copy();
        stat.setValue(value);
        return stat;
    }

    public void mergeStats(User gamePlayer, Map<String, Stat> stats, int multiplier) {
        for (var e : stats.entrySet()) {
            var statName = e.getKey();
            var value = e.getValue();
            StatUtil.merge(gamePlayer, statName, value, multiplier);
        }
    }

    public void equipStative(User gamePlayer, Stative stative) {
        mergeStats(gamePlayer, stative.getStats(), 1);
    }

    public void unequipStative(User gamePlayer, Stative stative) {
        mergeStats(gamePlayer, stative.getStats(), -1);
    }

}
