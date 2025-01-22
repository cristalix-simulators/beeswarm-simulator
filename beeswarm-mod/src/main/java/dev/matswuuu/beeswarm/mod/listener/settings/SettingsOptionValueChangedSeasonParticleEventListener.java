package dev.matswuuu.beeswarm.mod.listener.settings;

import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.addons.service.particle.SeasonParticleService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@SuppressWarnings("rawtypes")
public class SettingsOptionValueChangedSeasonParticleEventListener implements EventListener<SettingsOptionValueChangedEvent> {

    private static final String KEY = "season-particles";

    @Override
    public Class<SettingsOptionValueChangedEvent> getEventClass() {
        return SettingsOptionValueChangedEvent.class;
    }

    @Override
    public void onEvent(SettingsOptionValueChangedEvent event) {
        val option = event.getOption();
        if (!option.getKey().equals(KEY)) return;

        val particleService = BeanInjector.getInstance().get(SeasonParticleService.class);
        particleService.setAmount(option.getValue().getAsInt());
    }

}
