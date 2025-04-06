package dev.matswuuu.beeswarm.handler.reward;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.reward.Reward;
import dev.matswuuu.beeswarm.reward.RewardType;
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
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemRewardHandler implements RewardHandler {

    BeeSwarmGamePlayerService playerService;

    @Override
    public @NotNull Collection<BaseComponent> handle(User gamePlayer, Collection<Reward> rewards) {
        var components = new ArrayList<BaseComponent>();
        for (var reward : rewards) {
            if (reward.getType() != RewardType.ITEM) continue;
            if (!randomize(reward)) continue;

            var itemName = reward.getName();
            var amount = randomizeAmount(reward);
            playerService.addItem(gamePlayer, itemName, amount);

            var i18n = I18n.of(I18N.BEESWARM_UTIL_REWARD_ITEM,
                    I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(itemName),
                    Utils.formatNumber(amount)
            );

            components.add(new TranslatableComponent(i18n));
        }

        return components;
    }

}
