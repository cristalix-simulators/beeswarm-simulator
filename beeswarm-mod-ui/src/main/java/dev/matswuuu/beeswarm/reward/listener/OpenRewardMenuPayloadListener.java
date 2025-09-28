package dev.matswuuu.beeswarm.reward.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.reward.OpenRewardMenuPayload;
import dev.matswuuu.beeswarm.reward.RewardScreen;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenRewardMenuPayloadListener implements PayloadListener<OpenRewardMenuPayload> {

    SettingsService settingsService;

    @Override
    public Class<OpenRewardMenuPayload> getObjectType() {
        return OpenRewardMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.REWARD_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(OpenRewardMenuPayload payload) {
        if (!settingsService.getBoolean(Settings.ENABLE_REWARD_SCREEN)) return;

        val title = payload.getTitle();
        val honey = payload.getHoney();
        val items = payload.getItems();
        new RewardScreen(title, honey, items).open();
    }

}
