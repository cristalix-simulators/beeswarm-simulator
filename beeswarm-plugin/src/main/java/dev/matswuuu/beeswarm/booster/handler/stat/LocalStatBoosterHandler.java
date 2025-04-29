package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.StatBooster;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class LocalStatBoosterHandler extends StatBoosterHandler{

    public LocalStatBoosterHandler(Wada wada) {
        super(wada);
    }

    @Override
    public Collection<UUID> getPlayers(StatBooster booster) {
        return List.of(booster.getBuyer());
    }

    @Override
    public CompletableFuture<ru.cristalix.wada.module.booster.Booster> buildBooster(StatBooster booster) {
        var name = booster.getName();
        var wadaBooster = wada.getBoosterDispatcher().boosterBuilder()
                .iconEmoji(String.format(I18NPattern.BOOSTER_EMOJI_PATTERN, name))
                .textBoost((int) (booster.getValue() * 100) + "%")
                .dependDescription(String.format(I18NPattern.BOOSTER_DESCRIPTION_PATTERN, name))
                .startMillis(booster.getStartTime())
                .endMillis(booster.getEndTime())
                .color(Color.getByName(booster.getType().getColor()))
                .canThx(true)
                .build();
        return CompletableFuture.completedFuture(wadaBooster);
    }

    @Override
    public boolean canApplyBooster(UUID playerId, Booster booster) {
        if (!(booster instanceof StatBooster)) return false;
        return booster.getType() == Booster.Type.LOCAL &&
                booster.getBuyer().equals(playerId);
    }

}
