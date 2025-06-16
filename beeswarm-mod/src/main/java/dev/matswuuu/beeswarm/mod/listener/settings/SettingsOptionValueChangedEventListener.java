package dev.matswuuu.beeswarm.mod.listener.settings;

import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;

import dev.matswuuu.beeswarm.mod.settings.SettingsServiceImpl;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings("rawtypes")
public class SettingsOptionValueChangedEventListener implements EventListener<SettingsOptionValueChangedEvent> {

    SettingsServiceImpl settingsService;

    @Override
    public Class<SettingsOptionValueChangedEvent> getEventClass() {
        return SettingsOptionValueChangedEvent.class;
    }

    @Override
    public void onEvent(SettingsOptionValueChangedEvent event) {
        val option = event.getOption();
        settingsService.setValue(option.getName(), option.getValue());
    }

}
