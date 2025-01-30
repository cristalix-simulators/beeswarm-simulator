package dev.matswuuu.beeswarm.handler.reward;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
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

    @NotNull
    @Override
    public Collection<BaseComponent> handle(User user, Reward reward) {
        var items = reward.getItems();
        if (items.isEmpty()) return Set.of();

        var givenItems = playerService.addItems(user, items);

        var components = new ArrayList<BaseComponent>();
        for (var e : givenItems.entrySet()) {
            var i18n = I18n.of(I18N.BEESWARM_UTIL_REWARD_ITEM,
                    e.getKey().getLocalizedName(),
                    Utils.formatNumber(e.getValue())
            );

            components.add(new TranslatableComponent(i18n));
        }

        return components;
    }

}
