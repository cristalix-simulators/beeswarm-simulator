package dev.matswuuu.beeswarm.battlepass;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.battlepass.data.BattlePassMissionData;
import dev.matswuuu.beeswarm.battlepass.data.BattlePassMissionPeriodData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BattlePassService {

    GamePlayerService gamePlayerService;
    RewardService rewardService;
    BattlePassConfiguration configuration;

    @Scheduled(fixedRate = 15, timeUnit = TimeUnit.SECONDS)
    public void updatePlayersMissions() {
        for (var gamePlayer : gamePlayerService.getOnlineGamePlayers(User.class)) {
            updateMissions(gamePlayer);
        }
    }

    private BattlePassMissionPeriod getNewMissionPeriod(BattlePassUpdatePeriod period) {
        var missions = configuration.getMissions().stream()
                .filter(v -> v.updatePeriod() == period)
                .map(BattlePassMissionData::of)
                .collect(Collectors.toList());
        return new BattlePassMissionPeriodData()
                .setUpdatePeriod(period)
                .setMissions(missions);
    }

    public void initMissions(User gamePlayer) {
        var battlePassData = gamePlayer.getBattlePassData();
        if (battlePassData.getMissionPeriods().isEmpty()) {
            var periods = Arrays.stream(BattlePassUpdatePeriod.values())
                    .map(this::getNewMissionPeriod)
                    .collect(Collectors.toList());
            battlePassData.setMissionPeriods(periods);
        }
    }

    public void updateMissions(User gamePlayer) {
        var battlePassData = gamePlayer.getBattlePassData();

        var periods = battlePassData.getMissionPeriods().stream()
                .map(period -> {
                    var periodData = (BattlePassMissionPeriodData) period;
                    var updatePeriod = periodData.getUpdatePeriod();
                    if (!periodData.shouldUpdate() ||
                            updatePeriod.getTime().toMillis() <= 0) return period;

                    log.info("Updating period '{}' for player {}",
                            updatePeriod, gamePlayer.getId());

                    return getNewMissionPeriod(updatePeriod);
                })
                .toList();
        battlePassData.setMissionPeriods(periods);
    }

    public BattlePassMissionData updateMission(BattlePassMissionData mission) {
        var missionProperties = configuration.getMissions().stream()
                .filter(v -> v.updatePeriod() == mission.getUpdatePeriod())
                .filter(v -> v.type() == mission.getType())
                .filter(v -> v.key().equals(mission.getKey()))
                .findFirst()
                .orElse(null);

        if (missionProperties == null) {
            log.info("No mission properties found for update period {}, type {}, key {}",
                    mission.getUpdatePeriod(), mission.getType(), mission.getKey());
            return null;
        }

        mission.setExperienceReward(missionProperties.experienceReward())
                .setRequired(missionProperties.required());
        return mission;
    }

    public void completeMissions(User gamePlayer,
                                 QuestRequirement requirement,
                                 Map<String, Double> map) {
        var battlePassData = gamePlayer.getBattlePassData();
        for (var period : battlePassData.getMissionPeriods()) {
            for (var mission : period.getMissions()) {
                var missionData = (BattlePassMissionData) mission;
                if (!missionData.isCanGetReward()) continue;
                if (missionData.getType() != requirement) continue;

                var progress = map.getOrDefault(missionData.getKey(), 0D).longValue();
                mission.setProgress(mission.getProgress() + progress);
            }
        }
    }

    public void addMissionXp(User gamePlayer, BattlePassMissionData missionData) {
        var battlePassData = gamePlayer.getBattlePassData();
        var currentXp = battlePassData.getExperience() + missionData.getExperienceReward();
        var level = battlePassData.getLevel();
        var nextLevel = configuration.getRequiredExperience();
        var maxLevel = configuration.getLevels().size();

        while (currentXp > nextLevel) {
            currentXp -= nextLevel;
            level++;
        }

        battlePassData.setExperience(currentXp);
        battlePassData.setLevel(Math.min(level, maxLevel));
    }

    public void rewardPlayer(User gamePlayer, int level, String tier) {
        var reward = configuration.getLevels().get(level).get(tier);
        rewardService.reward(
                gamePlayer,
                I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_CLAIMED_REWARD,
                null,
                Set.of(reward)
        );
    }

}
