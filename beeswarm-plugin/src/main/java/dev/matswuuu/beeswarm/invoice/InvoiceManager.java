package dev.matswuuu.beeswarm.invoice;

import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.InvoiceService;
import ru.cristalix.core.network.ISocketClient;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class InvoiceManager implements Listener {

    SchedulerService schedulerService;
    IInvoiceService invoiceService;
    List<InvoiceGroup> invoiceGroups;
    Map<String, InvoiceElement> invoiceElements;

    @MessageHandler("bss:request-donate")
    public void userRequestScreen(@Sender User user) {
        ModTransferManager.get().send("bss:load-donate-screen", user, invoiceGroups);
        openDonateScreen(user);
    }

    @MessageHandler("bss:update-donate")
    public void openDonateScreen(@Sender User user) {
        invoiceService.getBalanceData(user.getId()).thenAccept(balanceData -> {
            var map = new HashMap<>();

            var limitedItemsPurchased = user.getLimitedItemsPurchased();
            for (var group : invoiceGroups) {
                for (var element : group.elements()) {
                    var name = element.name();
                    if (!limitedItemsPurchased.containsKey(name)) continue;

                    var purchased = limitedItemsPurchased.containsKey(name);
                    map.put(name, purchased);
                }
            }

            ModTransferManager.get().send("bss:open-donate-screen", user,
                    balanceData.getTotalCrystals(), map);
        });
    }

    @MessageHandler("bss:donate-buy")
    public void buy(@Sender User user, String name, int amount) {
        var uuid = user.getId();
        var element = invoiceElements.get(name);
        var invoice = element.getInvoice(amount);

        log.info("{} tries to buy {}:{}", uuid, name, amount);

        // todo: remove
        I18n.sendTranslatableMessage(user, "beeswarm.success");
        new UserDonateEvent(user, element, amount).callEvent();


        // todo: uncomment
//        invoiceService.bill(uuid, invoice).thenAccept(result -> schedulerService.runTask(() -> {
//            System.out.println(result.getError());
//            System.out.println(result.getErrorMessage());
//            System.out.println(result.getTransactionResult().getCrystalsLeft());
//
//        log.info("{}({}) bought {}:{}",
//                user.getPlayer().getName(), user.getId(), name, amount);
//
//        I18n.sendTranslatableMessage(user, "beeswarm.success");
//            new UserDonateEvent(user, element, amount).callEvent();
//        }));
    }

}
