package org.matswuuu.user.badge;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.bear.Quest;
import org.matswuuu.user.Stats;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BadgeLevel {
    BadgeType type;
    Map<String, Integer> itemReward;
    Map<Stats, Double> buffs;
    Map<Quest.Requirement, Map<String, Double>> requirements;
    Map<Quest.Requirement, Map<String, Double>> completed;

    @NonFinal
    Quest.State state = Quest.State.IN_PROGRESS;

    public void complete(Quest.Requirement requirement, Map<String, Double> map) {
        if (!completed.containsKey(requirement) || (state != Quest.State.IN_PROGRESS)) return;

        val completedMap = completed.get(requirement);
        for (val e : map.entrySet())
            completedMap.merge(e.getKey(), e.getValue(), Double::sum);

        state = checkCompletion();
    }

    private Quest.State checkCompletion() {
        for (val requirementEntry : requirements.entrySet()) {
            val requirementMap = requirementEntry.getValue();
            val completedMap = completed.get(requirementEntry.getKey());

            for (val e : requirementMap.entrySet()) {
                val key = e.getKey();
                if (!completedMap.containsKey(key) ||
                        (completedMap.get(key) < e.getValue())) return Quest.State.COMPLETED;
            }
        }

        return Quest.State.IN_PROGRESS;
    }
}
