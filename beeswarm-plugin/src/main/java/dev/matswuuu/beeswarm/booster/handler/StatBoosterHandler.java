package dev.matswuuu.beeswarm.booster.handler;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.StatBooster;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterType;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.StatUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatBoosterHandler implements BoosterHandler<StatBooster> {

    Wada wada;

    private void changeStats(UUID playerId, StatBooster booster, int multiplier) {
        var user = GamePlayerUtil.getGamePlayer(playerId);
//        var percent = booster.getPercent();
//        StatUtil.merge(user, booster.getBuff(), percent * multiplier);
    }

    @Override
    public Collection<UUID> getPlayers(StatBooster booster) {
//        return List.of(booster.getOwnerId());
        return List.of();
    }

    @Override
    public CompletableFuture<ru.cristalix.wada.module.booster.Booster> buildBooster(StatBooster booster) {
//        var wadaBooster = wada.getBoosterDispatcher().boosterBuilder()
//                .dependDescription(I18n.of(
//                        I18NPattern.BOOSTER_DESCRIPTION_PATTERN.formatted(booster.getBoosterName())))
//                .iconEmoji(booster.getIconEmoji())
//                .textBoost((int) (booster.getPercent() * 100) + "%")
//                .startMillis(booster.getStartTime())
//                .endMillis(booster.getEndTime())
//                .color(Color.LIGHT_CIAN)
//                .build();
//        return CompletableFuture.completedFuture(wadaBooster);
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public boolean canApplyBooster(UUID playerId, Booster booster) {
        if (!(booster instanceof StatBooster)) return false;
        var type = booster.getType();
        return (type == Booster.Type.LOCAL && booster.getBuyer().equals(playerId)) ||
                type == Booster.Type.GLOBAL;
    }

    @Override
    public void applyBooster(UUID playerId, StatBooster booster) {
        changeStats(playerId, booster, 1);
    }

//    @Override
//    public void removeBooster(UUID playerId, StatBooster booster) {
//        changeStats(playerId, booster, -1);
//    }

}