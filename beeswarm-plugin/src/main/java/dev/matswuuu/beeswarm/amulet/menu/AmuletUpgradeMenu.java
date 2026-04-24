package dev.matswuuu.beeswarm.amulet.menu;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletConfiguration;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.amulet.payload.OpenUpgradeAmuletMenuPayload;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.dialog.data.Dialog;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletUpgradeMenu {

    AmuletService amuletService;
    BeeSwarmGamePlayerService playerService;
    MessageService messageService;
    AmuletConfiguration amuletConfiguration;
    StatService statService;
    Wada wada;

    private Map<String, Long> getUpgradeItems(AmuletDefinition amuletDefinition, Amulet amulet) {
        var nextLevel = amulet.getLevel();
        var list = amuletDefinition.getUpgradeItems();
        var baseItems = nextLevel >= list.size() ? list.getLast() : list.get(nextLevel);
        if (nextLevel >= 5) {
            return new HashMap<>();
        }
        var multiplier = (double) nextLevel / amuletConfiguration.getUpgradeLevelPeriod() *
                amuletConfiguration.getUpgradePriceMultiplier();

        var upgradeItems = new HashMap<>(baseItems);
        upgradeItems.replaceAll((_, amount) -> (long) (amount * multiplier));
        return upgradeItems;
    }

    public void open(User gamePlayer) {
        var amulets = gamePlayer.getAmulets();
        if (amulets.isEmpty()) {
            var dialog = Dialog.builder()
                    .focused(false)
                    .addDialogLine(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_3_TEXT)
                    .build();
            wada.getDialogManager().show(dialog, gamePlayer.getPlayer());
        } else {
            update(gamePlayer, amulets.getFirst());
        }
    }

    public void update(User gamePlayer, Amulet amulet) {
        var amuletDefinition = amuletService.getAmuletDefinition(amulet.getId());
        var upgradeItems = getUpgradeItems(amuletDefinition, amulet);

        var amulets = gamePlayer.getAmulets();
        var items = gamePlayer.getItems();

        var payload = new OpenUpgradeAmuletMenuPayload(
                amulets,
                amulets.indexOf(amulet),
                upgradeItems,
                items
        );
        messageService.send(gamePlayer.getPlayer(), MessageChannel.AMULET_UPGRADE_SCREEN_UPDATE,
                payload, JsonMessageSerializer.class);
    }

    public Amulet upgradeAmulet(User gamePlayer, Amulet amulet) {
        var amuletLevel = amulet.getLevel();
        var amuletDefinition = amuletService.getAmuletDefinition(amulet.getId());
        var upgradeItems = getUpgradeItems(amuletDefinition, amulet);
        if (upgradeItems.isEmpty()) return amulet;

        var gamePlayerItems = gamePlayer.getItems();
        for (var e : upgradeItems.entrySet()) {
            var itemName = e.getKey();
            var requiredAmount = e.getValue();
            var amount = gamePlayerItems.containsKey(itemName) ?
                    gamePlayerItems.get(itemName).getAmount() : 0;
            if (amount < requiredAmount) return null;
        }

        playerService.addItems(gamePlayer, upgradeItems, -1);

        // Remove the currently applied stats before mutating the same equipped amulet instance.
        statService.unequipStative(gamePlayer, amulet);
        amulet.setLevel(amuletLevel + 1);

        MessageUtil.sendMessage(
                gamePlayer,
                Palette.GREEN_LIGHT,
                I18N.BEESWARM_CHAT_AMULET_UPGRADE_AMULET_UPGRADED,
                I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(amulet.getId()),
                amuletLevel + 1
        );
        statService.equipStative(gamePlayer, amulet);
        amuletService.sendAmulet(gamePlayer, Set.of(amulet));

        return amulet;
    }

}
