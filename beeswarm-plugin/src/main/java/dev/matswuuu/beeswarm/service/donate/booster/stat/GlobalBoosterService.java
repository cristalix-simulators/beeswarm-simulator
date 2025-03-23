package dev.matswuuu.beeswarm.service.donate.booster.stat;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterType;
import dev.matswuuu.beeswarm.data.donate.booster.StatBoosterData;
import dev.matswuuu.beeswarm.service.donate.booster.BoosterService;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.booster.Booster;
import ru.cristalix.wada.util.Color;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@DependsOn("wada")
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlobalBoosterService implements BoosterService<StatBoosterData> {

    ITabService tabService;
    Wada wada;
    GamePlayerService gamePlayerService;

    private void changeStats(UUID playerId, StatBoosterData boosterData,
                             int multiplier) {
        var user = GamePlayerUtil.getGamePlayer(playerId);
        var percent = boosterData.getPercent();
        StatUtil.merge(user, boosterData.getBuff(), percent * multiplier);
    }

    @Override
    public Collection<UUID> getPlayers(BoosterData boosterData) {
        return gamePlayerService.getOnlinePlayerIds();
    }

    @Override
    public CompletableFuture<Booster> buildBooster(StatBoosterData boosterData) {
        var playerId = boosterData.getOwnerId();
        return tabService.getTabView(playerId).getFormattedComponent(playerId).thenCompose(baseComponent -> {
            var booster = wada.getBoosterDispatcher().boosterBuilder()
                    .dependDescription(I18n.of(
                            I18NPattern.BOOSTER_DESCRIPTION_PATTERN.formatted(boosterData.getBoosterName())))
                    .iconEmoji(boosterData.getIconEmoji())
                    .textBoost((int) (boosterData.getPercent() * 100) + "%")
                    .startMillis(boosterData.getStartTime())
                    .endMillis(boosterData.getEndTime())
                    .color(Color.LIGHT_BLUE)
                    .player(baseComponent.toLegacyText())
//                    .canThx(true)
                    .build();
            return CompletableFuture.completedFuture(booster);
        });
    }

    @Override
    public boolean canApplyBooster(UUID playerId, BoosterData boosterData) {
        return boosterData.getBoosterType() == BoosterType.GLOBAL &&
                boosterData instanceof StatBoosterData;
    }

    @Override
    public void applyBooster(UUID playerId, StatBoosterData boosterData) {
        changeStats(playerId, boosterData, 1);
    }

    @Override
    public void removeBooster(UUID playerId, StatBoosterData boosterData) {
        changeStats(playerId, boosterData, -1);
    }

}
