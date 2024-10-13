package dev.matswuuu.beeswarm.invoice;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class InvoiceManager {

    SchedulerService schedulerService;
    IInvoiceService invoiceService;
    List<InvoiceGroup> invoiceGroups;
    Map<String, InvoiceElement> invoiceElements;

    public void loadScreen(User user) {
        ModTransferManager.get().send(ModTransferChannel.DONATE_SCREEN_LOAD, user, invoiceGroups);
        openDonateScreen(user);
    }

    public void openDonateScreen(User user) {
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

            ModTransferManager.get().send(ModTransferChannel.DONATE_SCREEN_OPEN, user,
                    balanceData.getCrystals() + balanceData.getCoins(), map);
        });
    }

    @MessageHandler(ModTransferChannel.DONATE_BUY)
    public void buy(@Sender User user, String name, int amount) {
        var uuid = user.getId();
        var element = invoiceElements.get(name);
        var invoice = element.getInvoice(amount);

        // todo: remove
        I18n.sendTranslatableMessage(user, "beeswarm.success");
        new UserDonateEvent(user, element, amount).callEvent();

        user.getPlayer().sendMessage("На время тестов донат выключен.");

//        todo: uncomment
//        if (uuid.equals(UUID.fromString("b05e4b16-2b9c-11ee-8a22-a620890c036c"))) {
//            new UserDonateEvent(user, element, amount).callEvent();
//            return;
//        }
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
