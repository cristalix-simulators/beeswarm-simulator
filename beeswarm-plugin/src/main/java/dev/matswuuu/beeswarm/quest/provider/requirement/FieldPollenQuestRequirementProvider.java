package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.field.Field;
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
public class FieldPollenQuestRequirementProvider implements QuestRequirementProvider {

    private static final int MAX_FIELDS = 4;
    private static final int MIN_POLLEN = 100;
    private static final double SCALE_FACTOR = 0.1;

    FieldService fieldService;

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return EnumSet.of(
                QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD,
                QuestRequirement.COLLECT_RED_POLLEN_FROM_FIELD,
                QuestRequirement.COLLECT_BLUE_POLLEN_FROM_FIELD,
                QuestRequirement.COLLECT_WHITE_POLLEN_FROM_FIELD
        );
    }

    @Override
    public Map<QuestRequirement, Map<String, Long>> getRequirements(
            User gamePlayer, int hardness, Set<QuestRequirement> questRequirements) {
        var totalHoney = gamePlayer.getLeaderboardData().getOrDefault(LeaderboardKey.TOTAL_HONEY, 0D);
        var pollenAmount = (long) Math.ceil(SCALE_FACTOR * totalHoney + MIN_POLLEN);
        pollenAmount = Math.min(pollenAmount, 90_000_000L);

        var openFields = fieldService.getOpenFields(gamePlayer).stream()
                .filter(field -> field.getFieldColor() != Field.FieldColor.INFINITIVE)
                .toList();

        var fieldsAmount = (int) Math.min(1 + Math.ceil(openFields.size() * hardness / 100D), MAX_FIELDS);
        var fields = RandomUtil.getRandomElements(openFields, fieldsAmount);

        var requirements = new HashMap<QuestRequirement, Map<String, Long>>(fieldsAmount);
        for (var field : fields) {
            var requirement = RandomUtil.getRandomElement(questRequirements);
            requirements.computeIfAbsent(requirement, _ -> new HashMap<>())
                    .put(field.getName(), pollenAmount);
        }

        return requirements;
    }

}
