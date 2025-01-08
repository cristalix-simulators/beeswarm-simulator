package dev.matswuuu.beeswarm.listener.donate;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.invoice.GamePlayerDonateEvent;
import dev.matswuuu.beeswarm.invoice.InvoiceManager;
import dev.matswuuu.beeswarm.packet.donate.GamePlayerDonateBuyPacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import ru.cristalix.core.coupons.ICouponsService;
import ru.cristalix.core.invoice.IInvoiceService;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerDonateBuyPacketListener implements MessageListener<GamePlayerDonateBuyPacket> {

    private static final String BYPASS = "beeswarm.admin.donate-bypass";
    private static final String PROD_PROFILE = "prod";

    SchedulerService schedulerService;
    InvoiceManager invoiceManager;
    ICouponsService couponsService;
    IInvoiceService invoiceService;
    Environment environment;

    @Override
    public String getChannel() {
        return ModTransferChannel.DONATE_BUY;
    }

    @Override
    public void onPacketReceived(GamePlayerDonateBuyPacket packet) {
        User user = packet.getGamePlayer();
        var player = user.getPlayer();
        var playerId = user.getId();
        var keyName = packet.getKeyName();
        var amount = packet.getAmount();
        var element = invoiceManager.getInvoiceElement(keyName);

        if (ArrayUtils.contains(environment.getActiveProfiles(), PROD_PROFILE)) {
            if (player.hasPermission(BYPASS)) {
                log.info("{} bypassing price for {}, {}", playerId, keyName, amount);
                new GamePlayerDonateEvent(user, element, amount).callEvent();
                return;
            }

            var price = (int) couponsService.priceWithDiscount(playerId, element.prices().get(amount));
            var invoice = element.getInvoice(price);

            invoiceService.bill(playerId, invoice).thenAccept(result -> schedulerService.runTask(() -> {
                if (result.getError() == null && result.getErrorMessage() == null) {
                    log.info("{}({}) bought {}:{}", player.getName(), playerId, keyName, amount);
                    I18n.sendTranslatableMessage(user, "beeswarm.success");
                    new GamePlayerDonateEvent(user, element, amount).callEvent();
                } else {
                    log.info("Error during buying donate: {}, {}", result.getError(), result.getErrorMessage());
                }
            }));
        } else {
            log.info("TEST: {} bypassing price for {}, {}", playerId, keyName, amount);
            new GamePlayerDonateEvent(user, element, amount).callEvent();
        }
    }

}
