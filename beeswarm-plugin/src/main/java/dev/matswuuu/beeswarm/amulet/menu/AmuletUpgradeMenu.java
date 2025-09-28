package dev.matswuuu.beeswarm.amulet.menu;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.payload.OpenUpgradeAmuletMenuPayload;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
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
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletUpgradeMenu {

    AmuletService amuletService;
    BeeSwarmGamePlayerService playerService;
    MessageService messageService;
    Wada wada;

    public void open(User gamePlayer) {
        var amuletMap = gamePlayer.getAmulets();
        if (amuletMap.isEmpty()) {
            var dialog = Dialog.builder()
                    .focused(false)
                    .addDialogLine(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_3_TEXT)
                    .build();
            wada.getDialogManager().show(dialog, gamePlayer.getPlayer());
            return;
        }

        var first = amuletMap.getCurrent().firstEntry();
        update(gamePlayer, first.getValue());
    }

    public void update(User gamePlayer, Amulet amulet) {
        var amuletDefinition = amuletService.getAmuletDefinition(amulet.getName());

        // Уровень изначально 1, так что нет надобности + 1
        var nextLevel = amulet.getLevel();
        var list = amuletDefinition.getUpgradeItems();
        var upgradeItems = nextLevel == list.size() ? Map.<String, Long>of() : list.get(nextLevel);

        var amulets = gamePlayer.getAmulets().values();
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
                .stats(new HashMap<>(amulet.getOriginalStats()))
                .level(amuletLevel + 1)
                .build();

        MessageUtil.sendMessage(
                gamePlayer,
                Palette.GREEN_LIGHT,
                I18N.BEESWARM_CHAT_AMULET_UPGRADE_AMULET_UPGRADED,
                I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(amuletName),
                amuletLevel + 1
        );
        amuletService.equipAmulet(gamePlayer, newAmulet, false);

        return newAmulet;
    }

}
