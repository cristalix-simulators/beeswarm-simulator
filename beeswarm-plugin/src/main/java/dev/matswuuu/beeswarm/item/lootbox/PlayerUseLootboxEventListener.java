package dev.matswuuu.beeswarm.item.lootbox;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.usable.lootbox.LootboxItem;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerUseLootboxEventListener {

    RewardService rewardService;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<LootboxItem> event) {
        var gamePlayer = event.getGamePlayer();
        var item = event.getItem();
        rewardService.reward(
                gamePlayer,
                I18n.of(I18N.BEESWARM_CHAT_REWARD_MODIFIER_BOX, item.getLocalizedName()),
                I18N.BEESWARM_ELEMENT_SCREEN_REWARD_RECEIVED_TITLE_MODIFIER_BOX,
                item.getRewards()
        );
    }

}
