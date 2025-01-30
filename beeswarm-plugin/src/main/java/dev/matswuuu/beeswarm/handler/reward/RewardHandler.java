package dev.matswuuu.beeswarm.handler.reward;

import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.user.data.User;
import net.md_5.bungee.api.chat.BaseComponent;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface RewardHandler {

    @NotNull
    Collection<BaseComponent> handle(User user, Reward reward);

}
