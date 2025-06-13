package dev.matswuuu.beeswarm.mod.listener.hide;

import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.val;

@Component
@SuppressWarnings("rawtypes")
public class SettingsOptionValueChangedHideListener implements EventListener<SettingsOptionValueChangedEvent> {

    @Override
    public Class<SettingsOptionValueChangedEvent> getEventClass() {
        return SettingsOptionValueChangedEvent.class;
    }

    @Override
    public void onEvent(SettingsOptionValueChangedEvent event) {
        val option = event.getOption();
        if (option.getName().equals(Settings.HIDE_PLAYERS)) {
            CommandUtils.sendCommand("hide", option.getValue().getAsBoolean());
        }
    }

}
