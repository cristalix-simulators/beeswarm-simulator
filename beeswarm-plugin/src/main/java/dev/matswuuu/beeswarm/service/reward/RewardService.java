package dev.matswuuu.beeswarm.service.reward;

import dev.matswuuu.beeswarm.handler.reward.RewardHandler;
import dev.matswuuu.beeswarm.reward.Reward;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RewardService {

    Collection<RewardHandler> rewardHandlers;

    public void reward(User user, String i18n, Collection<Reward> rewards) {
        var messageComponent = new TranslatableComponent(i18n);
        var components = rewardHandlers.stream()
                .flatMap(handler -> handler.handle(user, rewards).stream())
                .toArray(BaseComponent[]::new);
        var result = new ComponentBuilder(messageComponent)
                .append(components)
                .create();

        user.getPlayer().sendMessage(result);
    }

}
