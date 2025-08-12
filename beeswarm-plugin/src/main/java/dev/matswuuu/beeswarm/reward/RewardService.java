package dev.matswuuu.beeswarm.reward;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.chat.ChatConstant;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
import dev.matswuuu.beeswarm.reward.handler.RewardHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RewardService {

    Collection<RewardHandler> rewardHandlers;

    public void reward(User gamePlayer,
                       String chatMessage,
                       String screenTitle,
                       Collection<Reward> rewards,
                       double rewardMultiplier) {
        if (rewards.isEmpty()) return;

        var messageComponent = new TranslatableComponent(chatMessage);
        var builder = new ComponentBuilder(messageComponent);

        var totalRewards = new ArrayList<GivenReward>();
        for (var handler : rewardHandlers) {
            var givenRewards = handler.rewardPlayer(gamePlayer, rewards, rewardMultiplier);
            if (givenRewards.isEmpty()) continue;

            totalRewards.addAll(givenRewards);
            var messageComponents = handler.getMessage(givenRewards).toArray(BaseComponent[]::new);
            builder.append(messageComponents);
        }

        if (totalRewards.isEmpty()) return;

        var player = gamePlayer.getPlayer();
        MessageUtil.sendSystem(player, builder.create());

        if (screenTitle != null) {
            ModTransferManager.get().send(MessageChannel.REWARD_SCREEN_OPEN, player, screenTitle, totalRewards);
        }
    }

    public void reward(User gamePlayer,
                       String chatMessage,
                       String screenTitle,
                       Collection<Reward> rewards) {
        reward(gamePlayer, chatMessage, screenTitle, rewards, 1);
    }

}
