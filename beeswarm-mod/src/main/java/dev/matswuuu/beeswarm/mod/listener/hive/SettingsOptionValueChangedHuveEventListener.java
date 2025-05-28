package dev.matswuuu.beeswarm.mod.listener.hive;

import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlotService;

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
public class SettingsOptionValueChangedHuveEventListener implements EventListener<SettingsOptionValueChangedEvent> {

    HiveSlotService hiveSlotService;

    @Override
    public Class<SettingsOptionValueChangedEvent> getEventClass() {
        return SettingsOptionValueChangedEvent.class;
    }

    @Override
    public void onEvent(SettingsOptionValueChangedEvent event) {
        val option = event.getOption();
        if (!option.getName().equals(SettingsOption.SHOW_BEES_LEVEL)) return;

        val enabled = option.getValue().getAsBoolean();
        for (val hiveSlot : hiveSlotService.getHiveSlots().values()) {
            hiveSlot.setEnabled(enabled);
        }
    }

}
