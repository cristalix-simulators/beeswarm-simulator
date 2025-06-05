package dev.matswuuu.beeswarm.mod.listener.field.sprout;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import dev.matswuuu.beeswarm.mod.element.reward.ItemRewardScreen;
import dev.matswuuu.beeswarm.mod.element.reward.RewardItem;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutRewardPreviewLoadMessageListener implements MessageListener<RewardItem> {

    DynamicElementService dynamicElementService;

    @Override
    public Class<RewardItem> getObjectType() {
        return RewardItem.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.SPROUT_REWARDS_PREVIEW_OPEN;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<RewardItem> object) {
        dynamicElementService.<ItemRewardScreen>getLoadingElement(SettingsOption.ENABLE_REWARD_SCREEN).load(object);
    }

}
