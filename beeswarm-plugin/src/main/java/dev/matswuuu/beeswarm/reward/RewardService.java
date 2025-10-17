package dev.matswuuu.beeswarm.reward;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.payload.reward.OpenPossibleRewardMenuPayload;
import dev.matswuuu.beeswarm.payload.reward.OpenRewardMenuPayload;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.reward.handler.RewardHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RewardService {

    ItemService itemService;
    MessageService messageService;
    Collection<RewardHandler<?>> rewardHandlers;

    public void reward(User gamePlayer,
                       String chatMessage,
                       String screenTitle,
                       Collection<? extends AbstractReward> rewards,
                       double rewardMultiplier) {
        if (rewards.isEmpty()) return;

        var messageComponent = new TranslatableComponent(chatMessage);
        var builder = new ComponentBuilder(messageComponent);

        var totalRewards = new ArrayList<GivenReward>();
        for (var handler : rewardHandlers) {
            var supportedRewards = rewards.stream()
                    .filter(handler::supports)
                    .collect(Collectors.toSet());
            if (supportedRewards.isEmpty()) continue;

            var givenRewards = handler._rewardPlayer(gamePlayer, supportedRewards, rewardMultiplier);
            if (givenRewards.isEmpty()) continue;

            totalRewards.addAll(givenRewards);
            var messageComponents = handler.getMessage(givenRewards).toArray(BaseComponent[]::new);
            builder.append(messageComponents);
        }

        if (totalRewards.isEmpty()) return;

        var player = gamePlayer.getPlayer();
        MessageUtil.sendSystem(player, builder.create());

        if (screenTitle != null) {
            var honey = totalRewards.stream()
                    .filter(reward -> reward.getName().equals("HONEY"))
                    .map(GivenReward::getAmount)
                    .findFirst()
                    .orElse(0D);
            var items = totalRewards.stream()
                    .filter(reward -> itemService.itemExists(reward.getName()))
                    .map(reward -> itemService.deserializeItem(reward.getName()).setAmount((long) reward.getAmount()))
                    .filter(Objects::nonNull)
                    .toList();

            var payload = new OpenRewardMenuPayload(screenTitle, honey.longValue(), items);
            messageService.send(player, MessageChannel.REWARD_MENU_OPEN,
                    payload, JsonMessageSerializer.class);
        }
    }

    public void reward(User gamePlayer,
                       String chatMessage,
                       String screenTitle,
                       Collection<? extends AbstractReward> rewards) {
        reward(gamePlayer, chatMessage, screenTitle, rewards, 1);
    }

    public void openPossibleRewardMenu(User gamePlayer,
                                       Collection<? extends AbstractReward> rewards) {
        var possibleRewards = new ArrayList<OpenPossibleRewardMenuPayload.PossibleReward>();
        for (var reward : rewards) {
            var name = reward.getName();
            var min = reward instanceof Reward r ? r.getMin() : 1;
            var max = reward instanceof Reward r ? r.getMax() : 1;
            var probability = reward.getProbability();

            // TODO: Refactor
            var localizedName = I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name);
            possibleRewards.add(new OpenPossibleRewardMenuPayload.PossibleReward(name, localizedName, min, max, probability));
        }
        var payload = new OpenPossibleRewardMenuPayload(possibleRewards);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.POSSIBLE_REWARD_MENU_OPEN,
                payload, JsonMessageSerializer.class);
    }

}
