package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.bear.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PollenConversionService {

    GuideService guideService;

    public void convert(User gamePlayer, Bee bee) {
        var pollen = CalculationUtil.calculate(
                gamePlayer,
                Map.of(),
                Set.of(StatName.CONVERT_RATE),
                List.of(gamePlayer.getSubscriptions().containsKey("honey_speed") ? 2D : 1D),
                bee.getProductionAmount()
        );
        pollen = Math.min(pollen, gamePlayer.getPollen());
        instantConvert(gamePlayer, pollen);

        if (gamePlayer.getGuideState().getCurrentNpc() == 3) {
            guideService.start(gamePlayer, 4);
        }

        if (gamePlayer.getPollen() < 1) {
            gamePlayer.setConverting(false);
            ModTransferManager.get().send(ModTransferChannel.HIVE_CONVERT, gamePlayer, false);
            gamePlayer.setPollen(0);
        }
    }

    public boolean instantConvert(User user, double pollen, boolean bypass) {
        if (!bypass && pollen == 0) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_POLLEN);
            return false;
        }

        var honey = pollen * user.getStatMap().getValue(StatName.HONEY_PER_POLLEN);

        new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, honey).callEvent();
        var userLeaderboardData = user.getLeaderboardData();
        userLeaderboardData.merge(LeaderboardKey.TOTAL_HONEY, honey, Double::sum);

        user.setHoney(user.getHoney() + honey);
        user.setPollen(Math.max(user.getPollen() - pollen, 0));

        return true;
    }

    public boolean instantConvert(User user, double pollen) {
        return instantConvert(user, pollen, false);
    }

}
