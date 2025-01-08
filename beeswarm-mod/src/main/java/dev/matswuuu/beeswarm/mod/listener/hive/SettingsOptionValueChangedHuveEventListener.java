package dev.matswuuu.beeswarm.mod.listener.hive;

import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlot;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.service.hide.HideService;
import dev.matswuuu.beeswarm.mod.utils.SettingsConstants;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings("rawtypes")
public class SettingsOptionValueChangedHuveEventListener implements EventListener<SettingsOptionValueChangedEvent> {

    @AutowiredBean
    HiveSlotService hiveSlotService;

    @Override
    public Class<SettingsOptionValueChangedEvent> getEventClass() {
        return SettingsOptionValueChangedEvent.class;
    }

    @Override
    public void onEvent(SettingsOptionValueChangedEvent event) {
        val option = event.getOption();
        if (!option.getKey().equals(SettingsConstants.SHOW_BEES_LEVEL)) return;

        val enabled = option.getValue().getAsBoolean();
        for (val hiveSlot : hiveSlotService.getHiveSlots()) {
            hiveSlot.setEnabled(enabled);
        }
    }

}
