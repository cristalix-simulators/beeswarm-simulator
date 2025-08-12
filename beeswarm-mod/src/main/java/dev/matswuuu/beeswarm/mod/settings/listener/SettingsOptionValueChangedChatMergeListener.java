package dev.matswuuu.beeswarm.mod.settings.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.val;

@Component
@SuppressWarnings("rawtypes")
public class SettingsOptionValueChangedChatMergeListener implements EventListener<SettingsOptionValueChangedEvent> {

    @Override
    public Class<SettingsOptionValueChangedEvent> getEventClass() {
        return SettingsOptionValueChangedEvent.class;
    }

    @Override
    public void onEvent(SettingsOptionValueChangedEvent event) {
        val option = event.getOption();
        if (!option.getName().equals(Settings.MERGE_CHATS)) return;

        ModTransferManager.get().send(MessageChannel.CHAT_MERGE, option.getValue().getAsBoolean());
    }

}
