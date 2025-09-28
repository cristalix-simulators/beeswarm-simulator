package dev.matswuuu.beeswarm.celebration.easter;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.celebration.easter.data.CelebrationEasterData;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.alert.data.HotBarMessage;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import gg.cristalix.wada.math.V3;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

import java.util.Collection;
import java.util.HashSet;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CelebrationEasterManager {

    Collection<Integer> bunnies = new HashSet<>();
    BeeSwarmGamePlayerService playerService;
    Wada wada;

    private void onPlayerFound(Player player, Location location) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var celebrationData = (CelebrationEasterData) gamePlayer.getCelebrationDataMap()
                .computeIfAbsent("easter", _ -> new CelebrationEasterData());
        var found = celebrationData.getFound();
        var key = location.toBlockKey();

        if (found.contains(key)) {
            var message = HotBarMessage.builder()
                    .message(I18N.BEESWARM_CELEBRATION_EASTER_ALERT_ALREADY_FOUND)
                    .build();
            wada.getAlertManager().sendHotBarMessage(message, player);
        } else {
            found.add(key);
            var foundCount = found.size();
            var total = bunnies.size();

            var message = HotBarMessage.builder()
                    .message(I18n.of(I18N.BEESWARM_CELEBRATION_EASTER_ALERT_FOUND, foundCount, total))
                    .build();
            wada.getAlertManager().sendHotBarMessage(message, player);

            if (total == foundCount) {
                MessageUtil.sendMessage(gamePlayer, Palette.GREEN, I18N.BEESWARM_CELEBRATION_EASTER_NOTIFICATION_GOT_REWARD);
                playerService.addItem(gamePlayer, ItemName.CERTAIN_EGG_EASTER, 1);
            } else {
                MessageUtil.sendMessage(gamePlayer, Palette.GREEN, I18N.BEESWARM_CELEBRATION_EASTER_NOTIFICATION_FIND_ALL);
            }
        }
    }

    public void spawnBunny(Location location) {
        var bunnyNpc = FlexibleNPC.builder()
                .customName("\uE320")
                .entityType(EntityType.RABBIT)
                .entityScaleData(new V3(0.8, 0.8, 0.8))
                .location(location)
                .shouldLookAtPlayer(true)
                .onPlayerRightClick((player, _) -> onPlayerFound(player, location))
                .build();

        wada.getFlexibleNPCManager().add(bunnyNpc);
        bunnies.add(bunnyNpc.getNpcData().getEntityId());
    }

    public void removeBunnies() {
        var npcManager = wada.getFlexibleNPCManager();
        for (var bunnyId : bunnies) {
            var npc = npcManager.getNpc(bunnyId);
            npcManager.remove(npc);
        }
        bunnies.clear();
    }

}
