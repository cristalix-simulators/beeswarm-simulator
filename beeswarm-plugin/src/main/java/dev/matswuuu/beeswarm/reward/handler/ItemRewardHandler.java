package dev.matswuuu.beeswarm.reward.handler;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.reward.GivenReward;
import dev.matswuuu.beeswarm.data.reward.RewardType;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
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

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemRewardHandler implements RewardHandler<Reward> {

    BeeSwarmGamePlayerService playerService;

    @Override
    public boolean supports(AbstractReward reward) {
        return reward instanceof Reward;
    }

    @Override
    public @NotNull Collection<GivenReward> rewardPlayer(User gamePlayer,
                                                         Collection<Reward> rewards,
                                                         double rewardMultiplier) {
        var givenRewards = new ArrayList<GivenReward>();
        for (var reward : rewards) {
            if (reward.getType() != RewardType.ITEM) continue;
            if (!reward.randomize()) continue;

            var itemName = reward.getName();
            var amount = (long) (reward.randomizeAmount() * rewardMultiplier);
            if (amount < 1) continue;

            var item = playerService.addItem(gamePlayer, itemName, amount);
            givenRewards.add(new GivenReward(itemName, amount, item));
        }
        return givenRewards;
    }

    @Override
    public @NotNull Collection<BaseComponent> getMessage(Collection<GivenReward> rewards) {
        var components = new ArrayList<BaseComponent>();
        for (var reward : rewards) {
            var itemName = reward.getName();
            var amount = reward.getAmount();
            var i18n = I18n.of(I18N.BEESWARM_UTIL_REWARD_ITEM,
                    I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(itemName),
                    Utils.formatNumber(amount)
            );
            components.add(new TranslatableComponent(i18n));
        }
        return components;
    }

}
