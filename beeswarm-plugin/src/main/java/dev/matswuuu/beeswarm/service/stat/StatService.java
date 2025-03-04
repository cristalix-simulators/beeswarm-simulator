package dev.matswuuu.beeswarm.service.stat;

import dev.matswuuu.beeswarm.creator.stat.StatCreator;
import dev.matswuuu.beeswarm.user.data.PercentageStat;
import dev.matswuuu.beeswarm.user.data.Stat;
import dev.matswuuu.beeswarm.user.data.StatMap;
import dev.matswuuu.beeswarm.utils.Utils;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatService {

    Map<String, Stat> defaultStatMap = new HashMap<>();
    Collection<StatCreator> creators;

    @PostConstruct
    public void init() {
        for (var creator : creators) {
            defaultStatMap.putAll(creator.createStatNameMap());
        }
    }

    public void fillMap(StatMap statMap) {
        for (var e : defaultStatMap.entrySet()) {
            statMap.put(e.getKey(), e.getValue().clone());
        }
    }

    public List<String> getCharacteristics(StatMap statMap, boolean active) {
        var map = statMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getValue()));
        return getCharacteristics(map, active);
    }

    public List<String> getCharacteristics(Map<String, Float> buffs, boolean active) {
        if (buffs == null) return new ArrayList<>();
        return buffs.entrySet().stream()
                .map(e -> {
                    var stat = defaultStatMap.get(e.getKey());
                    var number = e.getValue() * (stat instanceof PercentageStat ? 100 : 1);
                    return stat.i18nOf(active, stat.getI18NKey(), Utils.formatNumber(number));
                })
                .collect(Collectors.toList());
    }

    public String getLocalizedName(String statName) {
        return defaultStatMap.get(statName).getI18NKey();
    }

    public Stat getStat(String name, float value) {
        var stat = defaultStatMap.get(name).clone();
        stat.setValue(value);
        return stat;
    }

}
