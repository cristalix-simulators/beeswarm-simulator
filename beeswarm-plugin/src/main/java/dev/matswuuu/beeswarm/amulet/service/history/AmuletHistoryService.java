package dev.matswuuu.beeswarm.amulet.service.history;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.amulet.data.Amulet;
import dev.matswuuu.beeswarm.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.service.donate.DonateService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.TransactionCategory;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletHistoryService {

    AmuletService amuletService;
    DonateService donateService;

    public int getRestorationPrice(Amulet amulet) {
        var stats = amulet.getStats().values();
        var positive = stats.stream().filter(v -> v > 0).count();
        var negative = stats.size() - positive;
        return (int) (positive * 5 - negative * 2);
    }

    public void openAmuletHistory(User gamePlayer) {
        var amuletMap = gamePlayer.getAmulets();
        var lastAmulets = amuletMap.getLast();
        ModTransferManager.get().send(ModTransferChannel.AMULET_HISTORY_SCREEN_OPEN, gamePlayer, lastAmulets);
    }

    public void restoreAmulet(User gamePlayer, int amuletIndex) {
        var lastAmulets = gamePlayer.getAmulets().getLast();
        if (amuletIndex >= lastAmulets.size()) return;

        var amulet = lastAmulets.get(amuletIndex);
        var invoice = Invoice.builder()
                .price(getRestorationPrice(amulet))
                .category(TransactionCategory.GAME_ITEM)
                .allowBonuses(true)
                .description("amulet-restoration")
                .humanDescription("Восстановление амулета")
                .build();
        donateService.buy(gamePlayer, invoice).thenAccept(_ -> {
            lastAmulets.remove(amuletIndex);
            I18n.sendTranslatableMessage(gamePlayer, I18N.BEESWARM_CHAT_AMULET_HISTORY_AMULET_RESTORED, amulet.getLocalizedName());
            amuletService.equipAmulet(gamePlayer, amulet, true);
        });
    }

}
