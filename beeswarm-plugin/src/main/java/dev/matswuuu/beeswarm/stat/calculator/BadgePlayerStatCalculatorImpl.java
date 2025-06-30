package dev.matswuuu.beeswarm.stat.calculator;

import dev.matswuuu.beeswarm.badge.service.BadgeService;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BadgePlayerStatCalculatorImpl implements PlayerStatCalculator {

    BadgeService badgeService;

    @Override
    public Map<String, Float> calculatePlayerStats(User gamePlayer) {
        var statMap = new HashMap<String, Float>();
        for (var badgeData : gamePlayer.getBadges().values()) {
            var badge = badgeService.getBadge(badgeData.getName());
            var index = badgeData.getType().ordinal();
            var stat = badge.buff();
            var value = badge.buffValues().get(index);
            statMap.put(stat, value);
        }

        return statMap;
    }

}
