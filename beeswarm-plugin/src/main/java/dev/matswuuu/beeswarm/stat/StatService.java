package dev.matswuuu.beeswarm.stat;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.stat.provider.StatProvider;
import dev.matswuuu.beeswarm.stat.data.PercentageStat;
import dev.matswuuu.beeswarm.stat.data.Stat;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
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
    Map<String, Stat> defaultStatMap = new LinkedHashMap<>();
    Collection<StatProvider> providers;
    Multimap<UUID, String> subscriberMap = HashMultimap.create();

    @PostConstruct
    public void init() {
        for (var creator : providers) {
            var stats = creator.getStats();
            stats.forEach(stat -> defaultStatMap.put(stat.getName(), stat));
        }
    }

    public List<Stat> getStats(Map<String, Float> map) {
        return map.entrySet().stream()
                .map(e -> getStat(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    public List<String> getCharacteristics(Map<String, Float> buffs, boolean active) {
        if (buffs == null) return new ArrayList<>();
        return buffs.entrySet().stream()
                .map(e -> {
                    var stat = defaultStatMap.get(e.getKey());
                    var number = e.getValue() * (stat instanceof PercentageStat ? 100 : 1);
                    return stat.i18nOf(active, stat.getLocalizedName(), Utils.formatNumber(number));
                })
                .collect(Collectors.toList());
    }

    public String getLocalizedName(String statName) {
        return defaultStatMap.get(statName).getLocalizedName();
    }

    public Stat getStat(String name, float value) {
        var stat = defaultStatMap.get(name).clone();
        stat.setValue(value);
        return stat;
    }

    public void mergeStats(User gamePlayer, Map<String, Float> stats, int multiplier) {
        var updatedStats = new HashMap<String, Float>();
        for (var e : stats.entrySet()) {
            var statName = e.getKey();
            var value = e.getValue();
            var stat = StatUtil.merge(gamePlayer, statName, value, multiplier);
            updatedStats.put(statName, stat.getValue());
        }
        invokeSubscriber(gamePlayer.getId(), updatedStats);
    }

    public void subscribe(UUID playerId, String statName) {
        subscriberMap.put(playerId, statName);
    }

    public void unsubscribe(UUID playerId) {
        subscriberMap.removeAll(playerId);
    }

    public void invokeSubscriber(UUID playerId, Map<String, Float> updatedStats) {
        var stats = subscriberMap.get(playerId);
        var filtered = updatedStats.entrySet().stream()
                .filter(e -> stats.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        if (filtered.isEmpty()) return;

        ModTransferManager.get().send(MessageChannel.STAT_UPDATE, playerId, filtered);
    }

}
