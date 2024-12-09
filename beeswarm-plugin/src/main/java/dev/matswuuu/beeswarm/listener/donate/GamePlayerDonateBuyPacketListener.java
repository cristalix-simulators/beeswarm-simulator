package dev.matswuuu.beeswarm.listener.donate;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.invoice.InvoiceManager;
import dev.matswuuu.beeswarm.packet.donate.GamePlayerDonateBuyPacket;
import dev.matswuuu.beeswarm.socket.packet.donate.GamePlayerBuyDonatePacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.event.packet.PacketReceivedEvent;
import dev.matswuuu.sprukkit.library.message.listener.PacketListener;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.network.SocketClient;

import java.awt.desktop.AppForegroundListener;
import java.util.UUID;

@Command(aliases = "a")
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerDonateBuyPacketListener implements ApplicationListener<PacketReceivedEvent<?>> {

    private static final String BYPASS = "beeswarm.staff.donate-bypass";

    ConfigurableApplicationContext context;

    @CommandHandler
    public void a() {
        System.out.println(Thread.currentThread());

        context.publishEvent(new PacketReceivedEvent<>(new GamePlayerDonateBuyPacket(null,null, 1)));
    }

    SchedulerService schedulerService;
    InvoiceManager invoiceManager;
    IInvoiceService invoiceService;

    String socketNamespace;
    ISocketClient socketClient;

//    @Override
//    public String getChannel() {
//        return ModTransferChannel.DONATE_BUY;
//    }
//
//    @Override
//    public void onPacketReceived(GamePlayerDonateBuyPacket packet) {
//        User user = packet.getGamePlayer();
//        var player = user.getPlayer();
//        var playerId = user.getId();
//        var keyName = packet.getKeyName();
//        var amount = packet.getAmount();
//        var element = invoiceManager.getInvoiceElement(keyName);
//
//        if (player.hasPermission(BYPASS)) {
//            new UserDonateEvent(user, element, amount).callEvent();
//            return;
//        }
//
//        var invoice = element.getInvoice(amount);
//        invoiceService.bill(playerId, invoice).thenAccept(result -> schedulerService.runTask(() -> {
//            if (result.getError() == null && result.getErrorMessage() == null) {
//                log.info("{}({}) bought {}:{}", player.getName(), playerId, keyName, amount);
//                I18n.sendTranslatableMessage(user, "beeswarm.success");
//
//                var socketPacket = GamePlayerBuyDonatePacket.builder()
//                        .playerId(playerId)
//                        .donateKey(keyName)
//                        .amount(amount)
//                        .build();
//                socketClient.write(socketNamespace, socketPacket);
//
//                new UserDonateEvent(user, element, amount).callEvent();
//            } else {
//                log.info("Error during buying donate: {}, {}", result.getError(), result.getErrorMessage());
//            }
//        }));
//    }

    @Override
    public void onApplicationEvent(PacketReceivedEvent<?> event) {
        System.out.println("DDDD " + event);

    }

}
