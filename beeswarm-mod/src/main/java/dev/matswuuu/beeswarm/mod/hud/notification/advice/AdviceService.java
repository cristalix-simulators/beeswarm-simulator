package dev.matswuuu.beeswarm.mod.hud.notification.advice;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.hud.notification.service.NotificationService;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.service.configuration.ConfigurationService;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.color.Palette;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AdviceService implements Manager {

    private static final int TOTAL = 0;

    SettingsService settingsService;
    NotificationService notificationService;

    private void sendAdvice() {
//        val number = RandomUtils.nextInt(0, TOTAL);
        val number = RandomUtils.nextInt(1, 6);
        val advice = String.format(I18NPattern.ADVICE_PATTERN, number);
        notificationService.send(advice, Palette.GREEN);
    }

    @Override
    public void initialize() {
        Enginex.getTimerManager().every(TimeUnit.MINUTES.toSeconds(3), self -> {
            if (settingsService.getBoolean("enable-advices")) sendAdvice();
        });
    }

}
