package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GooQuestRequirementProvider implements QuestRequirementProvider{

    private static final int BEES_AMOUNT = 10;
    private static final int MIN_POLLEN = 100;
    private static final double SCALE_FACTOR = 0.1;

    FieldService fieldService;

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return EnumSet.of(
                QuestRequirement.COLLECT_GOO,
                QuestRequirement.COLLECT_GOO_FROM_FIELD
        );
    }

    @Override
    public Map<QuestRequirement, Map<String, Long>> getRequirements(
            User gamePlayer, int hardness, Set<QuestRequirement> questRequirements) {
        if (gamePlayer.getBees().getAmount() <= BEES_AMOUNT) return Map.of();

        var totalHoney = gamePlayer.getLeaderboardData().getOrDefault(LeaderboardKey.TOTAL_HONEY, 0D);
        var pollenAmount = (long) Math.ceil(SCALE_FACTOR * totalHoney + MIN_POLLEN);
        var requirements = new HashMap<QuestRequirement, Map<String, Long>>();

        if (RandomUtils.nextBoolean() && questRequirements.contains(QuestRequirement.COLLECT_GOO)) {
            requirements.computeIfAbsent(QuestRequirement.COLLECT_GOO, _ -> new HashMap<>())
                    .put(QuestRequirement.EMPTY_KEY, pollenAmount);
        }

        if (questRequirements.contains(QuestRequirement.COLLECT_GOO_FROM_FIELD)) {
            var openFields = fieldService.getOpenFields(gamePlayer);
            var fieldsAmount = (int) Math.min(openFields.size() * hardness / 1_000D, 2);
            var fields = RandomUtil.getRandomElements(openFields, fieldsAmount);
            for (var field : fields) {
                requirements.computeIfAbsent(QuestRequirement.COLLECT_GOO_FROM_FIELD, _ -> new HashMap<>())
                        .put(field.getName(), pollenAmount);
            }
        }

        return requirements;
    }

}
