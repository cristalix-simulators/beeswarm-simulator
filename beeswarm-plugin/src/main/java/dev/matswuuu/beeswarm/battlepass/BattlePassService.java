package dev.matswuuu.beeswarm.battlepass;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.battlepass.data.BattlePassMissionData;
import dev.matswuuu.beeswarm.battlepass.data.BattlePassMissionPeriodData;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.data.reward.P13nReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.SoundUtil;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.Sound;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import ru.cristalix.core.p13n.IP13nService;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BattlePassService {

    RewardService rewardService;
    IP13nService p13nService;
    Environment environment;
    BattlePassConfiguration configuration;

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
        if (!battlePassData.getMissionPeriods().isEmpty()) return;

        var periods = Arrays.stream(BattlePassUpdatePeriod.values())
                .map(this::getNewMissionPeriod)
                .collect(Collectors.toList());
        battlePassData.setMissionPeriods(periods);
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
                    MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT,
                            I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_MISSIONS_UPDATE, updatePeriod.localizedName());
                    SoundUtil.playSound(gamePlayer.getPlayer(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP);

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
                if (mission == null) continue;

                var missionData = (BattlePassMissionData) mission;
                if (!missionData.isCanGetReward()) continue;
                if (missionData.getType() != requirement) continue;

                var currentProgress = mission.getProgress();
                var required = missionData.getRequired();
                if (currentProgress >= required) continue;

                var progress = map.getOrDefault(missionData.getKey(), 0D).longValue();
                var totalProgress = Math.min(currentProgress + progress, required);
                mission.setProgress(totalProgress);

                if (totalProgress >= required) {
                    missionData.setCanGetReward(false);
                    addMissionXp(gamePlayer, missionData);

                    MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT,
                            I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_MISSION_COMPLETE);
                    SoundUtil.playSound(gamePlayer.getPlayer(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
                }
            }
        }
    }

    public void addMissionXp(User gamePlayer, BattlePassMissionData missionData) {
        var battlePassData = gamePlayer.getBattlePassData();
        var experienceReward = missionData.getExperienceReward();
        if (gamePlayer.isVip()) {
            experienceReward += (int) (experienceReward * 0.1);
        }
        if (battlePassData.getTiers().contains(BattlePassConfiguration.DONATE_TIER)) {
            experienceReward += (int) (experienceReward * 0.2);
        }

        var currentXp = battlePassData.getExperience() + experienceReward;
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
        var battlePassData = gamePlayer.getBattlePassData();
        battlePassData.getClaimedRewards().computeIfAbsent(level, _ -> new HashSet<>()).add(tier);

        log.info("Rewarded player {} for battle pass tier {} and level {}",
                gamePlayer.getId(), tier, level);

        var reward = configuration.getLevels().get(level).get(tier);
        if (reward instanceof Reward defaultReward) {
            rewardService.reward(
                    gamePlayer,
                    I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_CLAIMED_REWARD,
                    null,
                    Set.of(defaultReward)
            );
        } else if (reward instanceof P13nReward p13nReward) {
            if (ArrayUtils.contains(environment.getActiveProfiles(), "prod")) {
                p13nService.giveModel(gamePlayer.getId(), p13nReward.getModelId());
            } else {
                gamePlayer.getPlayer().sendMessage("Personalization reward is disabled on the test server");
            }
        }
    }

}
