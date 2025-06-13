package dev.matswuuu.beeswarm.mod.listener.settings;

import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.sprukkit.mod.addons.service.particle.SeasonParticleService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@SuppressWarnings("rawtypes")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SettingsOptionValueChangedSeasonParticleEventListener implements EventListener<SettingsOptionValueChangedEvent> {

    SeasonParticleService particleService;

    @Override
    public Class<SettingsOptionValueChangedEvent> getEventClass() {
        return SettingsOptionValueChangedEvent.class;
    }

    @Override
    public void onEvent(SettingsOptionValueChangedEvent event) {
        val option = event.getOption();
        if (option.getName().equals(Settings.SEASON_PARTICLES)) {
            val index = option.getValue().getAsInt();
            val particles = Settings.getParticlesAmount(12, index);
            particleService.setAmount(particles);
        }
    }

}
