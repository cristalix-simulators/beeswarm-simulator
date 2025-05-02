package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class LocalStatBoosterHandler extends StatBoosterHandler{

    @Override
    public Booster.Type getBoosterType() {
        return Booster.Type.LOCAL;
    }

    @Override
    public Collection<UUID> getPlayers(Booster booster) {
        return List.of(booster.getBuyer());
    }

    @Override
    public CompletableFuture<ru.cristalix.wada.module.booster.Booster> buildBooster(Booster booster) {
        var name = booster.getName();
        var wadaBooster = ru.cristalix.wada.module.booster.Booster.builder()
                .iconEmoji(String.format(I18NPattern.BOOSTER_EMOJI_PATTERN, name))
                .textBoost((int) (booster.getValue() * 100) + "%")
                .dependDescription(String.format(I18NPattern.BOOSTER_DESCRIPTION_PATTERN, name))
                .startMillis(booster.getStartTime())
                .endMillis(booster.getEndTime())
                .color(Color.getByName(booster.getType().getColor()))
                .build();
        return CompletableFuture.completedFuture(wadaBooster);
    }

    @Override
    public void applyBooster(Collection<Player> players, Booster booster) {
        super.applyBooster(players, booster);
        MessageUtil.sendMessage(
                players,
                Color.LIGHT_GREEN,
                I18N.BEESWARM_BOOSTER_REPLY_STARTED,
                booster.getLocalizedName()
        );
    }

    @Override
    public void removeBooster(Collection<Player> players, Booster booster) {
        super.removeBooster(players, booster);
        MessageUtil.sendMessage(
                players,
                Color.RED,
                I18N.BEESWARM_BOOSTER_REPLY_ENDED,
                booster.getLocalizedName()
        );
    }

    @Override
    public void extendBooster(Collection<Player> players, Booster booster, long milliseconds) {
        var extendTime = TimeFormatter.ofMilliseconds(milliseconds)
                .with(TimeFormatter.TimeField.DAY)
                .with(TimeFormatter.TimeField.HOUR)
                .with(TimeFormatter.TimeField.MINUTE)
                .with(TimeFormatter.TimeField.SECOND)
                .get();
        MessageUtil.sendMessage(
                players,
                Color.LIGHT_GREEN,
                I18N.BEESWARM_BOOSTER_REPLY_EXTENDED,
                booster.getLocalizedName(), extendTime
        );
    }

}
