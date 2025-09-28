package dev.matswuuu.beeswarm.stat;

import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.stat.configuration.StatConfiguration;
import dev.matswuuu.beeswarm.stat.provider.StatProvider;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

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

    public Map<String, Float> getDefaultValues() {
        return statConfiguration.getDefaultValues();
    }

    public List<Stat> getStats(Map<String, Float> map) {
        return map.entrySet().stream()
                .map(e -> getStat(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    // TODO: Refactor
    public List<String> getCharacteristics(Map<String, Stat> buffs, boolean active) {
        if (buffs == null) return new ArrayList<>();
        return buffs.values().stream()
                .map(stat -> {
                    var number = stat.getValue() * (stat instanceof PercentageStat ? 100 : 1);
                    return stat.i18nOf(active, stat.getLocalizedName(), Utils.formatNumber(number));
                })
                .collect(Collectors.toList());
    }

    public List<String> getCharacteristics2(Map<String, Float> buffs, boolean active) {
        if (buffs == null) return new ArrayList<>();
        return buffs.entrySet().stream()
                .map(e -> {
                    var v = e.getValue();
                    var stat = getStat(e.getKey(), v);
                    var number = stat.getValue() * (stat instanceof PercentageStat ? 100 : 1);
                    return stat.i18nOf(active, stat.getLocalizedName(), Utils.formatNumber(number));
                })
                .collect(Collectors.toList());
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
            var value = e.getValue().getValue();
            StatUtil.merge(gamePlayer, statName, value, multiplier);
        }
    }

}
