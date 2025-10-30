package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.common.constant.WadaTranslate;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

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
    public CompletableFuture<gg.cristalix.wada.component.booster.data.Booster> buildBooster(Booster booster) {
        var wadaBooster = gg.cristalix.wada.component.booster.data.Booster.builder()
                .emoji(booster.getEmoji())
                .title("x" + (int) (booster.getValue() * 100) + "%")
                .description(booster.getDescription())
                .startTimestamp(booster.getStartTime())
                .endTimestamp(booster.getEndTime())
                .color(Palette.getByName(booster.getType().getColor()))
                .ownerName(WadaTranslate.BOOSTER_LOCAL)
                .build();
        return CompletableFuture.completedFuture(wadaBooster);
    }

    @Override
    public void applyBooster(Collection<Player> players, Booster booster) {
        super.applyBooster(players, booster);
        MessageUtil.sendMessage(
                players,
                Palette.GREEN_LIGHT,
                I18N.BEESWARM_BOOSTER_REPLY_STARTED,
                booster.getLocalizedName()
        );
    }

    @Override
    public void removeBooster(Collection<Player> players, Booster booster) {
        super.removeBooster(players, booster);
        MessageUtil.sendMessage(
                players,
                Palette.RED,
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
                Palette.GREEN_LIGHT,
                I18N.BEESWARM_BOOSTER_REPLY_EXTENDED,
                booster.getLocalizedName(), extendTime
        );
    }

}
