package dev.matswuuu.beeswarm.mod.event.settings.option;

import dev.matswuuu.beeswarm.mod.screen.settings.option.SettingsOption;
import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
public class SettingsOptionValueChangedEvent<T extends SettingsOption<?>> extends AbstractEvent {

    T option;

}
