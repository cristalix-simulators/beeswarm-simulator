package dev.matswuuu.beeswarm.mod.listener.hive;

import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlot;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.utils.SettingsConstants;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorldChangeHiveSlotLevelEventListener implements EventListener<WorldChangeEvent> {

    @AutowiredBean
    HiveSlotService hiveSlotService;
    @AutowiredBean
    SettingsService settingsService;

    @Override
    public Class<WorldChangeEvent> getEventClass() {
        return WorldChangeEvent.class;
    }

    @Override
    public void onEvent(WorldChangeEvent event) {
        val enabled = settingsService.getBoolean(SettingsConstants.SHOW_BEES_LEVEL);
        val isStartWorld = event.getTo().equals(WorldName.START);

        for (val hiveSlot : hiveSlotService.getHiveSlots()) {
            hiveSlot.setEnabled(enabled && isStartWorld);
        }
    }

}
