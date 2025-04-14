package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.StatBooster;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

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
        return Bukkit.getOnlinePlayers();
    }

    @Override
    public CompletableFuture<ru.cristalix.wada.module.booster.Booster> buildBooster(StatBooster booster) {
        var element = booster.getElement();
        var playerId = booster.getBuyer();
        return tabService.getTabView(playerId).getFormattedComponent(playerId).thenCompose(baseComponent -> {
            var wadaBooster = wada.getBoosterDispatcher().boosterBuilder()
                    .iconEmoji(element.getIconEmoji())
                    .textBoost((int) (wadaBooster.getValue() * 100) + "%")
                    .dependDescription(element.getDependDescription())
                    .startMillis(wadaBooster.getStartTime())
                    .endMillis(wadaBooster.getEndTime())
                    .color(Color.getByName(element.getColor()))
                    .player(baseComponent)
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
//        var players = Bukkit.getOnlinePlayers();
        // var itemStack
        // localized booster name
        // thx for booster
        // todo: send system message
        wada.getAlertManager().sendItemTitle();
    }

    @Override
    public void removeBooster(Collection<UUID> playerIds, StatBooster booster) {
        super.removeBooster(playerIds, booster);
        // todo: send system message
    }

}
