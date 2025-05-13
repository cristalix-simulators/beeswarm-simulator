package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldQuestRequirementProvider implements QuestRequirementProvider {

    private static final int POLLEN_FACTOR = 25;
    private static final int MAX_REQUIREMENTS = 2;

    FieldService fieldService;

    @Override
    public Set<QuestRequirement> getRequirement() {
        return EnumSet.of(
                QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD,
                QuestRequirement.COLLECT_RED_POLLEN_FROM_FIELD,
                QuestRequirement.COLLECT_BLUE_POLLEN_FROM_FIELD,
                QuestRequirement.COLLECT_WHITE_POLLEN_FROM_FIELD,
                QuestRequirement.COLLECT_GOO_FROM_FIELD
        );
    }

    @Override
    public Map<String, Double> getRequirements(User gamePlayer, int hardness) {
        var beesAmount = gamePlayer.getBees().getAmount();
        var totalHoney = gamePlayer.getLeaderboardData().getOrDefault(LeaderboardKey.TOTAL_HONEY, 0D);
        var fieldsAmount = (int) Math.min(beesAmount * hardness / 100D, MAX_REQUIREMENTS);

        var requirements = new HashMap<String, Double>(fieldsAmount);
//        for (var i = 0; i < fieldsAmount; i++) {
//            var pollenAmount = totalHoney / POLLEN_FACTOR * beesAmount;
//            requirements.put()
//        }
//
//        var fields = RandomUtil.getRandomElements(openFields, fieldsAmount);
//
//        for (var field : fields) {
//            requirements.put(field.getName(), pollenAmount);
//        }
        return requirements;
    }

}
