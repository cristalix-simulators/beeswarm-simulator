package dev.matswuuu.beeswarm.amulet.service.history;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletHistoryService {

    AmuletService amuletService;
    DonateService donateService;

    public void openAmuletHistory(User gamePlayer) {
        var amuletMap = gamePlayer.getAmulets();
        var lastAmulets = amuletMap.getLast();
        ModTransferManager.get().send(MessageChannel.AMULET_HISTORY_SCREEN_OPEN, gamePlayer, lastAmulets);
    }

    public void restoreAmulet(User gamePlayer, int amuletIndex) {
        var amulets = gamePlayer.getAmulets();
        var lastAmulets = amulets.getLast();
        if (amuletIndex >= lastAmulets.size()) return;

        var amulet = lastAmulets.get(amuletIndex);
        var currentAmulet = amulets.get(amulet.getType());
        donateService.buy(gamePlayer.getPlayer(), "amulet-restoration", 1).thenAccept(result -> {
            if (result.isSuccess()) {
                log.info("{} restored amulet {} with {}", gamePlayer.getId(), amulet, currentAmulet);
                lastAmulets.remove(amuletIndex);
                MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT,
                        I18N.BEESWARM_CHAT_AMULET_HISTORY_AMULET_RESTORED, amulet.getLocalizedName());
                amuletService.equipAmulet(gamePlayer, amulet, true);
            }
        });
    }

}
