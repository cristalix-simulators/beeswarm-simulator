package dev.matswuuu.beeswarm.service.listener.donate.booster;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.service.configuration.donate.booster.BoosterConfiguration;
import dev.matswuuu.beeswarm.service.event.GamePlayerBuyDonateEvent;
import dev.matswuuu.beeswarm.service.service.donate.booster.BoosterHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerBuyDonateBoosterEventListener implements ApplicationListener<GamePlayerBuyDonateEvent> {

    ObjectMapper objectMapper;
    BoosterConfiguration boosterConfiguration;
    BoosterHandler boosterHandler;

    @SneakyThrows
    @Override
    public void onApplicationEvent(@NotNull GamePlayerBuyDonateEvent event) {
        if (event.getCategory() != TransactionCategory.BOOSTER) return;

        var boosterName = event.getDonateKey();
        for (int i = 0; i < event.getAmount(); i++) {
            var properties = boosterConfiguration.getBooster(boosterName);
            var booster = (BoosterData) objectMapper.readValue(
                    properties.getJson().toString(), properties.getClazz());
            booster.setOwnerId(event.getPlayerId());
            boosterHandler.addBooster(booster);
        }
    }

}
