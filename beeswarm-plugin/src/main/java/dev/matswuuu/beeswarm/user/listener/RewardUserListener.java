package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.bear.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.PercentageStat;
import dev.matswuuu.beeswarm.utils.Humanizer;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RewardUserListener {

    private static final DecimalFormat FORMAT = new DecimalFormat("#,###.##");

    UserRepository userRepository;
    StatService statService;

    private TranslatableComponent getHoneyComponent(long honey) {
        return new TranslatableComponent(
                I18n.of(I18N.BEESWARM_UTIL_REWARD_HONEY, Utils.formatNumber(honey)));
    }

    private List<TranslatableComponent> getItemsComponents(Map<AbstractItem, Long> items) {
        var components = new ArrayList<TranslatableComponent>();
        for (var e : items.entrySet()) {
            components.add(new TranslatableComponent(
                    I18n.of(I18N.BEESWARM_UTIL_REWARD_ITEM, e.getKey().getLocalizedName(), Utils.formatNumber(e.getValue()))
            ));
        }
        return components;
    }

    private TranslatableComponent getBattlePointsComponent(int battlePoints) {
        var localizationKey = Humanizer.of(battlePoints)
                .key1(I18N.BEESWARM_UTIL_REWARD_BATTLE_POINT_X1)
                .key2(I18N.BEESWARM_UTIL_REWARD_BATTLE_POINT_X2)
                .key3(I18N.BEESWARM_UTIL_REWARD_BATTLE_POINT_X5)
                .get();
        return new TranslatableComponent(
                I18n.of(localizationKey, Utils.formatNumber(battlePoints)));
    }

    private List<TranslatableComponent> getStatsComponents(Map<String, Float> stats) {
        var components = new ArrayList<TranslatableComponent>();
        for (var e : stats.entrySet()) {
            var statName = e.getKey();
            var stat = statService.getStat(statName, e.getValue());
            var value = stat.getValue();
            var formatted  = stat instanceof PercentageStat ?
                    value * 100 + "%" : String.valueOf(value);
            components.add(new TranslatableComponent(I18n.of(
                    I18N.BEESWARM_UTIL_REWARD_STAT, stat.getI18NKey(), FORMAT.format(formatted))));
        }
        return components;
    }

    @GenericEventHandler
    public void onRewardUser(RewardUserEvent event) {
        var gamePlayer = event.getGamePlayer();
        var leaderboardData = gamePlayer.getLeaderboardData();

        var honey = event.getHoney();
        var items = event.getItems();
        var constantStats = event.getConstantStats();
        var battlePoints = event.getBattlePoints();

        var translatableComponents = new ArrayList<BaseComponent>();

        if (honey > 0) {
            gamePlayer.setHoney(gamePlayer.getHoney() + honey);
            leaderboardData.merge(LeaderboardKey.TOTAL_HONEY, (double) honey, Double::sum);
            translatableComponents.add(getHoneyComponent(honey));
        }
        if (items != null && !items.isEmpty()) {
            var i = items.entrySet().stream()
                    .collect(Collectors.toMap(
                            e -> userRepository.changeItemAmount(gamePlayer, e.getKey(), e.getValue()),
                            Map.Entry::getValue)
                    );
            translatableComponents.addAll(getItemsComponents(i));
        }
        if (battlePoints > 0) {
            leaderboardData.merge(LeaderboardKey.BATTLE_POINTS, (double) battlePoints, Double::sum);
            new UserCompleteTaskEvent(gamePlayer, QuestRequirement.ADD_BATTLEPOINT, battlePoints).callEvent();
            translatableComponents.add(getBattlePointsComponent(battlePoints));
        }
        if (constantStats != null && !constantStats.isEmpty()) {
            var statMap = gamePlayer.getStatMap();
            constantStats.forEach(statMap::putConstant);
            translatableComponents.addAll(getStatsComponents(constantStats));
        }

        if (!translatableComponents.isEmpty()) {
            var components = new ComponentBuilder(
                    new TranslatableComponent(event.getLocalizationKey()))
                    .append(translatableComponents.toArray(BaseComponent[]::new))
                    .create();
            gamePlayer.getPlayer().sendMessage(components);
        }
    }

}
