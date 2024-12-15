package dev.matswuuu.beeswarm.service.donate.booster.stat;

import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterType;
import dev.matswuuu.beeswarm.data.donate.booster.StatBoosterData;
import dev.matswuuu.beeswarm.service.donate.booster.BoosterService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.booster.Booster;
import ru.cristalix.wada.util.Color;

import java.util.Collection;
import java.util.UUID;

@DependsOn("wada")
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlobalBoosterService implements BoosterService<StatBoosterData> {

    Wada wada;
    GamePlayerService gamePlayerService;
    UserRepository userRepository;

    private void changeStats(UUID playerId, StatBoosterData boosterData,
                             int multiplier) {
        var user = UserUtil.getUser(playerId);
        var buff = Stats.valueOf(boosterData.getBuff());
        var percent = boosterData.getPercent();
        userRepository.changeStats(user, buff, percent * multiplier);
    }

    @Override
    public Collection<UUID> getPlayers(BoosterData boosterData) {
        return gamePlayerService.getOnlinePlayerIds();
    }

    @Override
    public Booster buildBooster(StatBoosterData boosterData) {
        return wada.getBoosterDispatcher().boosterBuilder()
                .iconEmoji(boosterData.getIconEmoji())
                .textBoost((int) (boosterData.getPercent() * 100) + "%")
                .startMillis(boosterData.getStartTime())
                .endMillis(boosterData.getEndTime())
                .color(Color.LIGHT_BLUE)
                .player(boosterData.getOwnerId())
                .canThx(true)
                .build();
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
