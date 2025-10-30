package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.beeswarm.utils.Utils;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.alert.data.ItemTitle;
import gg.cristalix.wada.util.WadaUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.tab.ITabService;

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
    public CompletableFuture<gg.cristalix.wada.component.booster.data.Booster> buildBooster(Booster booster) {
        var buyer = booster.getBuyer();
        return tabService.getDefaultTabView().getFormattedComponent(buyer).thenApply(baseComponent -> {
            var wadaBooster = gg.cristalix.wada.component.booster.data.Booster.builder()
                    .emoji(booster.getEmoji())
                    .title("x" +(int) (booster.getValue() * 100) + "%")
                    .description(booster.getDescription())
                    .startTimestamp(booster.getStartTime())
                    .endTimestamp(booster.getEndTime())
                    .color(Palette.getByName(booster.getType().getColor()))
                    .ownerName(baseComponent.toLegacyText())
                    .thankingEnabled(true)
                    .build();
            wadaBooster.getThankedPlayers().add(buyer);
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

            var itemTitle = ItemTitle.builder()
                    .title(title)
                    .subTitle(subtitle)
                    .itemStack(itemStack)
                    .build();
            wada.getAlertManager().sendItemTitle(itemTitle, players);

            MessageUtil.sendMessage(
                    players,
                    Palette.GREEN_LIGHT,
                    I18N.BEESWARM_BOOSTER_REPLY_STARTED,
                    I18n.of(I18N.BEESWARM_BOOSTER_GLOBAL_BOOSTER, localizedName, playerName)
            );
        });
    }

    @Override
    public void removeBooster(Collection<Player> players, Booster booster) {
        super.removeBooster(players, booster);
        getPlayerName(booster.getBuyer()).thenAccept(playerName ->
            MessageUtil.sendMessage(
                    players,
                    Palette.RED,
                    I18N.BEESWARM_BOOSTER_REPLY_ENDED,
                    I18n.of(I18N.BEESWARM_BOOSTER_GLOBAL_BOOSTER, booster.getLocalizedName(), playerName)
            )
        );
    }

    @Override
    public void extendBooster(Collection<Player> players, Booster booster, long milliseconds) {
        getPlayerName(booster.getBuyer()).thenAccept(playerName -> {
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
                    I18n.of(I18N.BEESWARM_BOOSTER_GLOBAL_BOOSTER, booster.getLocalizedName(), playerName), extendTime
            );
        });
    }

}
