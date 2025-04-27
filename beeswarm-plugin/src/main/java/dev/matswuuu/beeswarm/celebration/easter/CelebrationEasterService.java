package dev.matswuuu.beeswarm.celebration.easter;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.celebration.easter.data.CelebrationEasterData;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.datasync.EntityScaleData;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.util.UtilV3;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Collection;
import java.util.HashSet;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CelebrationEasterService {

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
            wada.getAlertManager()
                    .sendHotBarMessage(player, I18N.BEESWARM_CELEBRATION_EASTER_ALERT_ALREADY_FOUND);
        } else {
            found.add(key);
            var foundCount = found.size();
            var total = bunnies.size();

            wada.getAlertManager()
                    .sendHotBarMessage(player, I18n.of(I18N.BEESWARM_CELEBRATION_EASTER_ALERT_FOUND, foundCount, total));

            if (total == foundCount) {
                MessageUtil.sendMessage(gamePlayer, Color.GREEN, I18N.BEESWARM_CELEBRATION_EASTER_NOTIFICATION_GOT_REWARD);
                playerService.addItem(gamePlayer, ItemName.CERTAIN_EGG_EASTER, 1);
            } else {
                MessageUtil.sendMessage(gamePlayer, Color.GREEN, I18N.BEESWARM_CELEBRATION_EASTER_NOTIFICATION_FIND_ALL);
            }
        }
    }

    public void spawnBunny(Location location) {
        var npcManager = wada.getFlexibleNPCManager();
        var bunnyNpc = npcManager.npcBuilder()
                .name("\uE320")
                .entityType(EntityType.RABBIT)
                .entityScaleData(new EntityScaleData(0.8, 0.8, 0.8))
                .location(location)
                .lookAtPlayer(true)
                .onPlayerRightClick(player -> onPlayerFound(player, location))
                .build();
        npcManager.addNpc(bunnyNpc);
        bunnies.add(bunnyNpc.getEntityId());
    }

    public void removeBunnies() {
        var npcManager = wada.getFlexibleNPCManager();
        for (var bunnyId : bunnies) {
            var npc = npcManager.getNpc(bunnyId);
            npcManager.removeNpc(npc);
        }
        bunnies.clear();
    }

}
