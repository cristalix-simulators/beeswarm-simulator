package dev.matswuuu.beeswarm.handler.reward;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.user.data.User;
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

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletRewardHandler implements RewardHandler {

    AmuletService amuletService;

    @NotNull
    @Override
    public Collection<BaseComponent> handle(User user, Reward reward) {
        var components = new ArrayList<BaseComponent>();
        for (var amuletName : reward.getAmulets()) {
            amuletService.giveAmulet(user, amuletName);

            var i18n = I18n.of(I18N.BEESWARM_UTIL_REWARD_AMULET,
                    I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(amuletName));
            components.add(new TranslatableComponent(i18n));
        }

        return components;
    }

}
