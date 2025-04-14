package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.StatBooster;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;
import ru.cristalix.wada.util.WadaUtil;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlobalStatBoosterHandler extends StatBoosterHandler{

    ITabService tabService;

    public GlobalStatBoosterHandler(Wada wada, ITabService tabService) {
        super(wada);
        this.tabService = tabService;
    }

    @Override
    public Collection<UUID> getPlayers(StatBooster booster) {
        return WadaUtil.playersToUUIDCollection(Bukkit.getOnlinePlayers());
    }

    @Override
    public CompletableFuture<ru.cristalix.wada.module.booster.Booster> buildBooster(StatBooster booster) {
        var element = booster.getElement();
        var playerId = booster.getBuyer();
        return tabService.getTabView(playerId).getFormattedComponent(playerId).thenCompose(baseComponent -> {
            var wadaBooster = wada.getBoosterDispatcher().boosterBuilder()
                    .iconEmoji(element.getIconEmoji())
                    .textBoost((int) (booster.getValue() * 100) + "%")
//                    .dependDescription(element.getDependDescription())
                    .startMillis(booster.getStartTime())
                    .endMillis(booster.getEndTime())
                    .color(Color.getByName(element.getColor()))
                    .player(baseComponent.toLegacyText())
                    .canThx(true)
                    .build();
            return CompletableFuture.completedFuture(wadaBooster);
        });
    }

    @Override
    public boolean canApplyBooster(UUID playerId, Booster booster) {
        if (!(booster instanceof StatBooster)) return false;
        return booster.getType() == Booster.Type.GLOBAL;
    }

    @Override
    public void applyBooster(Collection<UUID> playerIds, StatBooster booster) {
        super.applyBooster(playerIds, booster);

        var buyer = booster.getBuyer();
        tabService.getTabView(buyer).getFormattedComponent(buyer).thenAccept(baseComponent -> {
            var players = WadaUtil.UUIDToPlayersCollection(playerIds);
            var itemStack = Utils.getTexturedItemStack(booster.getName());
            var title = I18NPattern.BOOSTER_DESCRIPTION_PATTERN;
            var subtitle = I18n.of(I18N.BEESWARM_ALERT_BOOSTER_THX_PLAYER_SUBTITLE, baseComponent.toLegacyText());
            wada.getAlertManager().sendItemTitle(players, itemStack, title, subtitle);
        });
    }

    @Override
    public void removeBooster(Collection<UUID> playerIds, StatBooster booster) {
        super.removeBooster(playerIds, booster);
        // todo: send system message
    }

}
