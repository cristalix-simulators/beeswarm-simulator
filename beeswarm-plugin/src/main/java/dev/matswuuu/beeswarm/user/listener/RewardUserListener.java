package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.Huminazer;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RewardUserListener {

    UserRepository userRepository;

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
        var localizationKey = Huminazer.of(battlePoints)
                .key1(I18N.BEESWARM_UTIL_REWARD_BATTLE_POINT_X1)
                .key2(I18N.BEESWARM_UTIL_REWARD_BATTLE_POINT_X2)
                .key3(I18N.BEESWARM_UTIL_REWARD_BATTLE_POINT_X5)
                .get();
        return new TranslatableComponent(
                I18n.of(localizationKey, Utils.formatNumber(battlePoints)));
    }

    @GenericEventHandler
    public void onRewardUser(RewardUserEvent event) {
        var user = event.getGamePlayer();
        var leaderboardData = user.getLeaderboardData();

        var honey = event.getHoney();
        var items = event.getItems();
        var battlePoints = event.getBattlePoints();

        var translatableComponents = new ArrayList<BaseComponent>();

        if (honey > 0) {
            user.setHoney(user.getHoney() + honey);
            leaderboardData.merge(LeaderboardKey.TOTAL_HONEY, honey, Long::sum);
            translatableComponents.add(getHoneyComponent(honey));
        }
        if (items != null && !items.isEmpty()) {
            var i = items.entrySet().stream()
                    .collect(Collectors.toMap(
                            e -> userRepository.changeItemAmount(user, e.getKey(), e.getValue()),
                            Map.Entry::getValue)
                    );
            translatableComponents.addAll(getItemsComponents(i));
        }
        if (battlePoints > 0) {
            user.setBattlePoints(user.getBattlePoints() + battlePoints);
            leaderboardData.merge(LeaderboardKey.BATTLE_POINTS, (long) battlePoints, Long::sum);
            new UserCompleteTaskEvent(user, QuestRequirement.ADD_BATTLEPOINT, battlePoints).callEvent();
            translatableComponents.add(getBattlePointsComponent(battlePoints));
        }

        if (!translatableComponents.isEmpty()) {
            var components = new ComponentBuilder(
                    new TranslatableComponent(event.getLocalizationKey()))
                    .append(translatableComponents.toArray(BaseComponent[]::new))
                    .create();
            user.getPlayer().sendMessage(components);
        }
    }

}
