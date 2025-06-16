package dev.matswuuu.beeswarm.particle;

import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.beeswarm.settings.SettingsServiceImpl;
import dev.matswuuu.sprukkit.mod.addons.service.particle.SeasonParticleService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SeasonParticleScheduled implements Manager {

    SettingsServiceImpl settingsService;
    SeasonParticleService particleService;

    @Override
    public void initialize() {
        particleService.enable();
        Enginex.getTimerManager().every(1, self -> {
            val index = settingsService.getInt(Settings.SEASON_PARTICLES);
            val particles = Settings.getParticlesAmount(12, index);
            particleService.setAmount(particles);
        });
    }

}
