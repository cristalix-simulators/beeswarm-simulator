package dev.matswuuu.beeswarm.utils;

import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.stat.data.StatMap;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;
import ru.cristalix.core.GlobalSerializers;

import java.util.*;
import java.util.stream.Collectors;

@UtilityClass
public class StatUtil {

    public Stat merge(User gamePlayer, String statName,
                      Stat stat, float m) {
        var playerStat = gamePlayer.getStatMap().get(statName);
        playerStat.sum(stat.getValue() * m);

        var multiplier = stat.getMultiplier();
        if (multiplier * m > 0) {
            playerStat.addMultiplier(multiplier);
        } else {
            playerStat.removeMultiplier(multiplier);
        }

        return playerStat;
    }

    public Stat merge(User user, String name, float value, int multiplier) {
        var stat = user.getStatMap().get(name);
        stat.sum(value * multiplier);
        return stat;
    }

    public void merge(User user, String name, float value) {
        merge(user, name, value, 1);
    }

    public void merge(User user, Map<String, Stat> map, int multiplier) {
        for (var e : map.entrySet()) {
            var name = e.getKey();
            var stat = e.getValue();
            merge(user, name, stat, multiplier);
        }
    }

    public List<String> getLocalized(Map<String, Stat> statMap) {
        return statMap.values().stream()
                .map(Stat::getI18n)
                .collect(Collectors.toList());
    }

    public Map<String, Stat> fromJson(JsonElement jsonElement) {
        try {
            if (jsonElement.isJsonObject()) {
                var statMap = new HashMap<String, Stat>();
                for (var e : jsonElement.getAsJsonObject().entrySet()) {
                    var key = e.getKey();
                    var value = e.getValue().getAsJsonObject();
                    var type = Stat.TYPE_MAP.get(value.get("type").getAsString());

                    var stat = GlobalSerializers.<Stat>fromJson(value, type);
                    stat.setName(key);
                    statMap.put(key, stat);
                }
                return statMap;
            } else if (jsonElement.isJsonArray()) {
                var statMap = new HashMap<String, Stat>();
                for (var j : jsonElement.getAsJsonArray()) {
                    var obj = j.getAsJsonObject().has("type") ?
                            j : j.getAsJsonObject().entrySet().iterator().next().getValue();

                    var type = Stat.TYPE_MAP.get(obj.getAsJsonObject().get("type").getAsString());
                    var stat = GlobalSerializers.<Stat>fromJson(obj, type);
                    statMap.put(stat.getName(), stat);
                }
                return statMap;
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid json element: %s".formatted(jsonElement), e);
        }

        throw new IllegalArgumentException("Invalid json element: %s".formatted(jsonElement));
    }

    public void prettyPrint(Map<String, Stat> statMap) {
        var stringBuilder = new StringBuilder();
        stringBuilder.append("==============================\n");
        for (var stat : statMap.values()) {
            stringBuilder.append(stat.getName())
                    .append(" > ")
                    .append("value: ").append(stat.getValue())
                    .append(" ")
                    .append("multiplier: ").append(stat.getMultiplier())
                    .append("\n");
        }
        System.out.println(stringBuilder);
    }

}
