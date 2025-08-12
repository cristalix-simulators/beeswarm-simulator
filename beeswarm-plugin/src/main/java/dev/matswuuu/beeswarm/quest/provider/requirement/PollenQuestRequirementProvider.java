package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
public class PollenQuestRequirementProvider implements QuestRequirementProvider {

    private static final int MAX_REQUIREMENTS = 2;
    private static final int MIN_POLLEN = 200;
    private static final double SCALE_FACTOR = 0.15;

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return EnumSet.of(
                QuestRequirement.COLLECT_ANY_POLLEN,
                QuestRequirement.COLLECT_RED_POLLEN,
                QuestRequirement.COLLECT_BLUE_POLLEN,
                QuestRequirement.COLLECT_WHITE_POLLEN
        );
    }

    @Override
    public Map<QuestRequirement, Map<String, Long>> getRequirements(
            User gamePlayer, int hardness, Set<QuestRequirement> questRequirements) {
        var beesAmount = gamePlayer.getBees().getAmount();
        var totalHoney = gamePlayer.getLeaderboardData().getOrDefault(LeaderboardKey.TOTAL_HONEY, 0D);
        var requirementsAmount = (int) Math.min(1 + Math.ceil(beesAmount * hardness / 100D), MAX_REQUIREMENTS);
        var pollenAmount = (long) Math.ceil(SCALE_FACTOR * totalHoney + MIN_POLLEN);
        pollenAmount = Math.min(pollenAmount, 90_000_000L);

        var requirements = new HashMap<QuestRequirement, Map<String, Long>>(requirementsAmount);
        for (var i = 0; i < requirementsAmount; i++) {
            var requirement = RandomUtil.getRandomElement(questRequirements);
            requirements.computeIfAbsent(requirement, _ -> new HashMap<>())
                    .put(QuestRequirement.EMPTY_KEY, pollenAmount);
        }

        return requirements;
    }

}
