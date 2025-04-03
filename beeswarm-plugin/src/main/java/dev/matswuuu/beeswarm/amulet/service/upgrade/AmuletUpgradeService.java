package dev.matswuuu.beeswarm.amulet.service.upgrade;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.data.Amulet;
import dev.matswuuu.beeswarm.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.permissions.PermissionContext;
import ru.cristalix.wada.Wada;

import java.util.HashMap;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletUpgradeService {

    AmuletService amuletService;
    BeeSwarmGamePlayerService playerService;
    Wada wada;

    public void openUpgradeScreen(User gamePlayer) {
        var amuletMap = gamePlayer.getAmulets();
        if (amuletMap.isEmpty()) {
            var dialogue = wada.getDialogModule().dialogBuilder()
                    .focused(true)
                    .addDialog(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_3_TEXT)
                    .build();
            dialogue.send(gamePlayer.getPlayer());
            return;
        }

        var first = amuletMap.getCurrent().firstEntry();
        updateUpgradeScreen(gamePlayer, first.getValue());
    }

    public void updateUpgradeScreen(User gamePlayer, Amulet amulet) {
        var amuletType = amulet.getType();
        var amuletDefinition = amuletService.getAmuletDefinition(amulet.getName());

        // Уровень изначально 1, так что нет надобности + 1
        var nextLevel = amulet.getLevel();
        var list = amuletDefinition.getUpgradeItems();
        var upgradeItems = nextLevel == list.size() ? Map.of() : list.get(nextLevel);
        ModTransferManager.get().send(MessageChannel.AMULET_UPGRADE_SCREEN_UPDATE,
                gamePlayer, amuletType, upgradeItems);
    }

    public Amulet upgradeAmulet(User gamePlayer, Amulet amulet) {
        var amuletName = amulet.getName();
        var amuletLevel = amulet.getLevel();
        var amuletDefinition = amuletService.getAmuletDefinition(amuletName);
        var itemsList = amuletDefinition.getUpgradeItems();
        if (amuletLevel >= itemsList.size()) return null;

        var upgradeItems = amuletDefinition.getUpgradeItems().get(amuletLevel);
        var gamePlayerItems = gamePlayer.getItems();

        for (var e : upgradeItems.entrySet()) {
            var itemName = e.getKey();
            var requiredAmount = e.getValue();
            var amount = gamePlayerItems.containsKey(itemName) ?
                    gamePlayerItems.get(itemName).getAmount() : 0;
            if (amount < requiredAmount) return null;
        }

        playerService.addItems(gamePlayer, upgradeItems, -1);

        var newAmulet = amulet.toBuilder()
                .stats(new HashMap<>(amulet.getStats()))
                .level(amuletLevel + 1)
                .build();

        var stats = newAmulet.getStats();
        stats.replaceAll((_, value) -> value * 1.15F);

        I18n.sendTranslatableMessage(
                gamePlayer,
                I18N.BEESWARM_CHAT_AMULET_UPGRADE_AMULET_UPGRADED,
                I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(amuletName),
                amuletLevel + 1
        );
        amuletService.equipAmulet(gamePlayer, newAmulet, false);

        return newAmulet;
    }

}
