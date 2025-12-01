package dev.matswuuu.beeswarm.reward.handler;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.amulet.menu.AmuletStashMenu;
import dev.matswuuu.beeswarm.data.reward.GivenReward;
import dev.matswuuu.beeswarm.data.reward.RewardType;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletRewardHandler implements RewardHandler<Reward> {

    AmuletService amuletService;

    @Override
    public boolean supports(AbstractReward reward) {
        return reward instanceof Reward;
    }

    @Override
    public @NotNull Collection<GivenReward> rewardPlayer(User gamePlayer,
                                                         Collection<Reward> rewards,
                                                         double rewardMultiplier) {
        var amulets = rewards.stream()
                .filter(reward -> reward.getType() == RewardType.AMULET)
                .collect(Collectors.toMap(AbstractReward::getName, AbstractReward::getProbability));

        if (amulets.isEmpty()) {
            return List.of();
        } else {
            var amulet = amuletService.giveAmulet(gamePlayer, amulets);
            return Set.of(new GivenReward(amulet.getName(), 1, amulet));
        }
    }

    @Override
    public @NotNull Collection<BaseComponent> getMessage(Collection<GivenReward> rewards) {
        var components = new ArrayList<BaseComponent>();
        for (var reward : rewards) {
            var amuletName = reward.getName();
            var i18n = I18n.of(I18N.BEESWARM_UTIL_REWARD_AMULET,
                    I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(amuletName));
            components.add(new TranslatableComponent(i18n));
        }
        return components;
    }

}
