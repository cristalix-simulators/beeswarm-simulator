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
public class AnyFieldQuestRequirementProvider implements QuestRequirementProvider {

    private static final int POLLEN_FACTOR = 100;
    private static final int MAX_FIELDS = 4;

    FieldService fieldService;

    @Override
    public Set<QuestRequirement> getRequirement() {
        return EnumSet.of(
                QuestRequirement.COLLECT_ANY_POLLEN,
                QuestRequirement.COLLECT_RED_POLLEN,
                QuestRequirement.COLLECT_BLUE_POLLEN,
                QuestRequirement.COLLECT_WHITE_POLLEN,
                QuestRequirement.COLLECT_GOO
        );
    }

    @Override
    public Map<String, Double> getRequirements(User gamePlayer, int hardness) {
        var beesAmount = gamePlayer.getBees().getAmount();
        var totalHoney = gamePlayer.getLeaderboardData().getOrDefault(LeaderboardKey.TOTAL_HONEY, 0D);
        var openFields = fieldService.getOpenFields(gamePlayer);
        var fieldsAmount = (int) Math.min(openFields.size() * hardness / 100D, MAX_FIELDS);

        var requirements = new HashMap<String, Double>(fieldsAmount);
//        for (var field : fields) {
//            var pollenAmount = totalHoney / POLLEN_FACTOR * beesAmount;
//            requirements.put(field.getName(), pollenAmount);
//        }
        return requirements;
    }

}
