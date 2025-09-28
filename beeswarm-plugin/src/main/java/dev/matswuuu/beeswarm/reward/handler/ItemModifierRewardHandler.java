package dev.matswuuu.beeswarm.reward.handler;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierService;
import dev.matswuuu.beeswarm.reward.GivenReward;
import dev.matswuuu.beeswarm.reward.RewardType;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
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
public class ItemModifierRewardHandler implements RewardHandler {

    BeeSwarmGamePlayerService playerService;
    ItemModifierService itemModifierService;

    @Override
    public @NotNull Collection<GivenReward> rewardPlayer(User gamePlayer,
                                                         Collection<Reward> rewards,
                                                         double rewardMultiplier) {
        var givenRewards = new ArrayList<GivenReward>();
        for (var reward : rewards) {
            if (reward.getType() != RewardType.ITEM_MODIFIER) continue;
            if (!randomize(reward)) continue;

            var modifier = itemModifierService.createModifier(reward.getName());

            playerService.addItem(gamePlayer, modifier, 1);
            givenRewards.add(new GivenReward(modifier.getId(), 1));
        }
        return givenRewards;
    }

    @Override
    public @NotNull Collection<BaseComponent> getMessage(Collection<GivenReward> rewards) {
        var components = new ArrayList<BaseComponent>();
        for (var reward : rewards) {
            var itemName = reward.getName();
            var i18n = I18n.of(I18N.BEESWARM_UTIL_REWARD_ITEM_MODIFIER,
                    I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(itemName)
            );
            components.add(new TranslatableComponent(i18n));
        }
        return components;
    }

}
