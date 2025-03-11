package dev.matswuuu.beeswarm.listener.donate;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.invoice.GamePlayerDonateEvent;
import dev.matswuuu.beeswarm.invoice.InvoiceManager;
import dev.matswuuu.beeswarm.packet.donate.GamePlayerDonateBuyPacket;
import dev.matswuuu.beeswarm.service.donate.DonateService;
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
public class GamePlayerDonateBuyMessageListener implements MessageListener<GamePlayerDonateBuyPacket> {

    SchedulerService schedulerService;
    DonateService donateService;
    InvoiceManager invoiceManager;

    @Override
    public String getChannel() {
        return ModTransferChannel.DONATE_BUY;
    }

    @Override
    public void onPacketReceived(GamePlayerDonateBuyPacket packet) {
        User gamePlayer = packet.getGamePlayer();
        var keyName = packet.getKeyName();
        var amount = packet.getAmount();

        var element = invoiceManager.getInvoiceElement(keyName);
        var price = element.prices().get(amount);
        price = donateService.applyDiscount(gamePlayer, price);
        var invoice = element.getInvoice(price);
        donateService.buy(gamePlayer, invoice).thenAccept(_ ->
                schedulerService.runTask(() ->
                        new GamePlayerDonateEvent(gamePlayer, element, amount).callEvent()
                )
        );
    }

}
