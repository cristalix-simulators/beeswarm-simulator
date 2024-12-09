package dev.matswuuu.beeswarm.listener.donate;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.invoice.InvoiceManager;
import dev.matswuuu.beeswarm.packet.donate.GamePlayerDonateBuyPacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.PacketListener;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.UUID;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerDonateBuyPacketListener implements PacketListener<GamePlayerDonateBuyPacket> {

    private static final String BYPASS = "beeswarm.staff.donate-bypass";

    SchedulerService schedulerService;
    InvoiceManager invoiceManager;
    IInvoiceService invoiceService;

    @Override
    public String getChannel() {
        return ModTransferChannel.DONATE_BUY;
    }

    @Override
    public void onPacketReceived(GamePlayerDonateBuyPacket packet) {
        User user = packet.getGamePlayer();
        var uuid = user.getId();
        var keyName = packet.getKeyName();
        var amount = packet.getAmount();

        var element = invoiceManager.getInvoiceElement(keyName);

        if (packet.getPlayer().hasPermission(BYPASS)) {
            new UserDonateEvent(user, element, amount).callEvent();
            return;
        }

        var invoice = element.getInvoice(amount);
        invoiceService.bill(uuid, invoice).thenAccept(result -> schedulerService.runTask(() -> {
            if (result.getError() == null && result.getErrorMessage() == null) {
                log.info("{}({}) bought {}:{}",
                        user.getPlayer().getName(), user.getId(), keyName, amount);
                I18n.sendTranslatableMessage(user, "beeswarm.success");
                new UserDonateEvent(user, element, amount).callEvent();
            } else {
                log.info("Error during buying donate: {}, {}", result.getError(), result.getErrorMessage());
            }
        }));
    }

}
