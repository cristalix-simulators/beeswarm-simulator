package dev.matswuuu.beeswarm.service.stat;

import dev.matswuuu.beeswarm.creator.stat.StatCreator;
import dev.matswuuu.beeswarm.user.data.PercentageStat;
import dev.matswuuu.beeswarm.user.data.Stat;
import dev.matswuuu.beeswarm.user.data.StatMap;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatService {

    Map<String, Stat> defaultStats = new HashMap<>();
    Collection<StatCreator> creators;

    @PostConstruct
    public void init() {
        for (var creator : creators) {
            defaultStats.putAll(creator.createStatsMap());
        }
    }

    public void fillMap(StatMap statMap) {
        for (var e : defaultStats.entrySet())
            statMap.put(e.getKey(), e.getValue().clone());
    }

    public List<String> getCharacteristics(Map<String, Float> buffs, boolean active) {
        if (buffs == null) return List.of();

        return buffs.entrySet().stream()
                .map(e -> {
                    var stat = defaultStats.get(e.getKey());
                    var number = e.getValue() * (stat instanceof PercentageStat ? 100 : 1);
                    return stat.i18nOf(active, stat.getName(), Utils.formatNumber(number));
                })
                .collect(Collectors.toList());
    }

}
