package dev.matswuuu.beeswarm.mod.listener.notification.cursor;

import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.hud.notification.cursor.CursorNotificationService;

import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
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
public class SettingsOptionValueChangedCursorNotificationListener implements EventListener<SettingsOptionValueChangedEvent> {

    CursorNotificationService cursorNotificationService;

    @Override
    public Class<SettingsOptionValueChangedEvent> getEventClass() {
        return SettingsOptionValueChangedEvent.class;
    }

    @Override
    public void onEvent(SettingsOptionValueChangedEvent event) {
        val option = event.getOption();
        if (option.getName().equals(SettingsOption.ENABLE_CURSOR_MESSAGE)) {
            cursorNotificationService.setEnabled(option.getValue().getAsBoolean());
        }
    }

}
