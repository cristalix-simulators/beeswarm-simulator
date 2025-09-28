package dev.matswuuu.beeswarm.reward.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.reward.OpenPossibleRewardMenuPayload;
import dev.matswuuu.beeswarm.payload.reward.OpenRewardMenuPayload;
import dev.matswuuu.beeswarm.reward.PossibleRewardElement;
import dev.matswuuu.beeswarm.reward.PossibleRewardMenu;
import dev.matswuuu.beeswarm.reward.RewardScreen;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.stream.Collectors;

@Component
public class OpenPossibleRewardMenuPayloadListener implements PayloadListener<OpenPossibleRewardMenuPayload> {

    @Override
    public Class<OpenPossibleRewardMenuPayload> getObjectType() {
        return OpenPossibleRewardMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.POSSIBLE_REWARD_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(OpenPossibleRewardMenuPayload payload) {
        // Fix multiple openings
        if (Enginex.getCurrentScreen() instanceof PossibleRewardMenu) return;

        val rewards = payload.getRewards().stream()
                .map(PossibleRewardElement::new)
                .collect(Collectors.toList());
        new PossibleRewardMenu(rewards).open();
    }

}
