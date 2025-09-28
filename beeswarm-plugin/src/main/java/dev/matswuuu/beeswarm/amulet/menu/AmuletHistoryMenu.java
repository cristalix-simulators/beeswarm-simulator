package dev.matswuuu.beeswarm.amulet.menu;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.payload.amulet.history.OpenAmuletHistoryMenuPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.cristalix.core.coupons.ICouponsService;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletHistoryMenu {

    private static final String KEY = "amulet-restoration";

    AmuletService amuletService;
    MessageService messageService;
    DonateService donateService;
    ICouponsService couponsService;

    public void open(User gamePlayer) {
        var amuletMap = gamePlayer.getAmulets();
        var lastAmulets = amuletMap.getLast();

        var price = donateService.getDonateItem(KEY).getPrice(1);
        var discount = couponsService.getDiscount(gamePlayer.getId()) / 100D;
        var payload = new OpenAmuletHistoryMenuPayload(lastAmulets, price, discount);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.AMULET_HISTORY_SCREEN_OPEN,
                payload, JsonMessageSerializer.class);
    }

    public void restoreAmulet(User gamePlayer, int amuletIndex) {
        var amulets = gamePlayer.getAmulets();
        var lastAmulets = amulets.getLast();
        if (amuletIndex >= lastAmulets.size()) return;

        var amulet = lastAmulets.get(amuletIndex);
        var currentAmulet = amulets.get(amulet.getType());
        donateService.buy(gamePlayer.getPlayer(), KEY, 1).thenAccept(result -> {
            if (result.isSuccess()) {
                log.info("{} restored amulet {} with {}", gamePlayer.getId(), amulet, currentAmulet);
                lastAmulets.remove(amuletIndex);
                amuletService.equipAmulet(gamePlayer, amulet, true);
            }
        });
    }

}
