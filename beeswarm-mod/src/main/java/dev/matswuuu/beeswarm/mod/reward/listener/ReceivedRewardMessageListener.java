package dev.matswuuu.beeswarm.mod.reward.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.reward.GivenReward;
import dev.matswuuu.beeswarm.mod.reward.RewardScreen;
import dev.matswuuu.beeswarm.mod.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.LinkedHashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ReceivedRewardMessageListener implements MessageListener<AdvancedByteBuf> {

    SettingsService settingsService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.REWARD_SCREEN_OPEN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        if (!settingsService.getBoolean(SettingsOption.ENABLE_REWARD_SCREEN)) return;

        val title = object.readString();
        val items = new LinkedHashMap<String, GivenReward>();
        val size = object.readInt();
        for (var i = 0; i < size; i++) {
            val name = object.readString();
            val amount = object.readLong();
            items.put(name, new GivenReward(name, amount));
        }

        new RewardScreen(title, items).open();
    }

}
