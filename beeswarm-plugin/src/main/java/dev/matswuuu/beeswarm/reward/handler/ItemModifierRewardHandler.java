package dev.matswuuu.beeswarm.reward.handler;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierService;
import dev.matswuuu.beeswarm.data.reward.GivenReward;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.ItemModifierReward;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.probability.ProbabilityMap;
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
public class ItemModifierRewardHandler implements RewardHandler<ItemModifierReward> {

    BeeSwarmGamePlayerService playerService;
    ItemModifierService itemModifierService;

    @Override
    public boolean supports(AbstractReward reward) {
        return reward instanceof ItemModifierReward;
    }

    @Override
    public @NotNull Collection<GivenReward> rewardPlayer(User gamePlayer,
                                                         Collection<ItemModifierReward> rewards,
                                                         double rewardMultiplier) {
        var givenRewards = new ArrayList<GivenReward>();
        for (var reward : rewards) {
            if (!reward.randomize()) continue;

            var rarity = new ProbabilityMap<>(reward.getRarities()).get();
            var name = "%s-%s".formatted(reward.getName(), rarity.name().toLowerCase());
            var modifier = itemModifierService.createModifier(name);

            var item = playerService.addItem(gamePlayer, modifier, 1);
            givenRewards.add(new GivenReward(modifier.getId(), 1, item));
        }
        return givenRewards;
    }

    @Override
    public @NotNull Collection<BaseComponent> getMessage(Collection<GivenReward> rewards) {
        var components = new ArrayList<BaseComponent>();
        for (var reward : rewards) {
            var modifier = (ItemModifier) reward.getData();
            var i18n = I18n.of(I18N.BEESWARM_UTIL_REWARD_ITEM_MODIFIER, modifier.getLocalizedName());
            components.add(new TranslatableComponent(i18n));
        }
        return components;
    }

}
