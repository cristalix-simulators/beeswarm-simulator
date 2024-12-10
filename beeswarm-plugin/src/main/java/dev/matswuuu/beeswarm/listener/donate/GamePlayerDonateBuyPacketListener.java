package dev.matswuuu.beeswarm.listener.donate;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.invoice.GamePlayerDonateEvent;
import dev.matswuuu.beeswarm.invoice.InvoiceManager;
import dev.matswuuu.beeswarm.packet.donate.GamePlayerDonateBuyPacket;
import dev.matswuuu.beeswarm.socket.packet.donate.GamePlayerBuyDonatePacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.PacketListener;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.network.ISocketClient;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerDonateBuyPacketListener implements PacketListener<GamePlayerDonateBuyPacket> {

    private static final String BYPASS = "beeswarm.admin.donate-bypass";
    private static final String PROD_PROFILE = "prod";

    SchedulerService schedulerService;
    InvoiceManager invoiceManager;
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

        if (player.hasPermission(BYPASS)) {
            log.info("{} bypassing price for {}, {}", playerId, keyName, amount);
            new GamePlayerDonateEvent(user, element, amount).callEvent();
            return;
        }

        if (ArrayUtils.contains(environment.getActiveProfiles(), PROD_PROFILE)) {
            var invoice = element.getInvoice(amount);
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
