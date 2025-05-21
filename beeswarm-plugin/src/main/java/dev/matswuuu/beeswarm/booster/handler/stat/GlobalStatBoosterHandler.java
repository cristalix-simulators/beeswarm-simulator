package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;
import ru.cristalix.wada.util.WadaUtil;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlobalStatBoosterHandler extends StatBoosterHandler {

    ITabService tabService;
    Wada wada;

    private CompletableFuture<String> getPlayerName(UUID playerId) {
        return tabService.getTabView(playerId)
                .getFormattedComponent(playerId)
                .thenApply(component -> component.toLegacyText());
    }

    @Override
    public Booster.Type getBoosterType() {
        return Booster.Type.GLOBAL;
    }

    @Override
    public Collection<UUID> getPlayers(Booster booster) {
        return WadaUtil.playersToUUIDCollection(Bukkit.getOnlinePlayers());
    }

    @Override
    public CompletableFuture<ru.cristalix.wada.module.booster.Booster> buildBooster(Booster booster) {
        var name = booster.getName();
        var playerId = booster.getBuyer();
        return tabService.getDefaultTabView().getFormattedComponent(playerId).thenApply(baseComponent -> {
            var wadaBooster = ru.cristalix.wada.module.booster.Booster.builder()
                    .iconEmoji(String.format(I18NPattern.BOOSTER_EMOJI_PATTERN, name))
                    .textBoost((int) (booster.getValue() * 100) + "%")
                    .dependDescription(String.format(I18NPattern.BOOSTER_DESCRIPTION_PATTERN, name))
                    .startMillis(booster.getStartTime())
                    .endMillis(booster.getEndTime())
                    .color(Color.getByName(booster.getType().getColor()))
                    .player(baseComponent.toLegacyText())
                    .canThx(true)
                    .build();
            wadaBooster.thxPlayer(playerId);
            return wadaBooster;
        });
    }

    @Override
    public void applyBooster(Collection<Player> players, Booster booster) {
        super.applyBooster(players, booster);
        getPlayerName(booster.getBuyer()).thenAccept(playerName -> {
            var boosterName = booster.getName();
            var localizedName = booster.getLocalizedName();
            var itemStack = Utils.getTexturedItemStack(boosterName);
            var title = I18n.of(I18N.BEESWARM_BOOSTER_ALERT_THX_PLAYER_TITLE, localizedName);
            var subtitle = I18n.of(I18N.BEESWARM_BOOSTER_ALERT_THX_PLAYER_SUBTITLE, playerName);
            wada.getAlertManager().sendItemTitle(players, itemStack, title, subtitle);

            MessageUtil.sendMessage(
                    players,
                    Color.LIGHT_GREEN,
                    I18N.BEESWARM_BOOSTER_REPLY_STARTED,
                    I18n.of(I18N.BEESWARM_BOOSTER_GLOBAL_BOOSTER, localizedName, playerName)
            );
        });
    }

    @Override
    public void removeBooster(Collection<Player> players, Booster booster) {
        super.removeBooster(players, booster);
        getPlayerName(booster.getBuyer()).thenAccept(playerName -> {
            MessageUtil.sendMessage(
                    players,
                    Color.RED,
                    I18N.BEESWARM_BOOSTER_REPLY_ENDED,
                    I18n.of(I18N.BEESWARM_BOOSTER_GLOBAL_BOOSTER, booster.getLocalizedName(), playerName)
            );
        });
    }

    @Override
    public void extendBooster(Collection<Player> players, Booster booster,
                              long milliseconds) {
        getPlayerName(booster.getBuyer()).thenAccept(playerName -> {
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
                    I18n.of(I18N.BEESWARM_BOOSTER_GLOBAL_BOOSTER, booster.getLocalizedName(), playerName), extendTime
            );
        });
    }

}
