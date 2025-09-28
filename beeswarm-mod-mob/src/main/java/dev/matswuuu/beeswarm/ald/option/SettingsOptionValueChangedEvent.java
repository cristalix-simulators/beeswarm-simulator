package dev.matswuuu.beeswarm.ald.option;

import dev.matswuuu.beeswarm.ald.settings.option.SettingsOption;
import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import lombok.EqualsAndHashCode;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
public class SettingsOptionValueChangedEvent<T extends SettingsOption> extends AbstractEvent {

    T option;

}
