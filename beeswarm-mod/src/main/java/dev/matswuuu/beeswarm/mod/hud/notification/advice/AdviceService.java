package dev.matswuuu.beeswarm.mod.hud.notification.advice;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.hud.notification.service.NotificationService;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsService;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.util.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AdviceService implements Manager {

    private static final long SEND_INTERVAL = TimeUnit.MINUTES.toSeconds(3);
    private static final int TOTAL = 0;

    SettingsService settingsService;
    NotificationService notificationService;

    private void sendAdvice() {
        if (!settingsService.getBoolean(Settings.HIDE_ADVICES)) return;

//        val number = RandomUtils.nextInt(0, TOTAL);
        val number = RandomUtils.nextInt(1, 6);
        val advice = String.format(I18NPattern.ADVICE_PATTERN, number);
        notificationService.send(advice, Palette.GREEN);
    }

    @Override
    public void initialize() {
        Enginex.getTimerManager().every(SEND_INTERVAL, self -> sendAdvice());
    }

}
