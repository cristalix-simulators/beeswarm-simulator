package dev.matswuuu.beeswarm.invoice;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.coupons.ICouponsService;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.network.packages.CouponsDataPackage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InvoiceManager {

    IInvoiceService invoiceService;
    ICouponsService couponsService;
    List<InvoiceGroup> invoiceGroups;
    Map<String, InvoiceElement> invoiceElements;

    public void loadScreen(User user) {
        ModTransferManager.get().send(MessageChannel.DONATE_SCREEN_LOAD, user, invoiceGroups);
        openDonateScreen(user);
    }

    @GenericEventHandler
    public void a(AsyncPlayerPreLoginEvent event) {
        couponsService.cacheData(event.getUniqueId());
    }

    public void openDonateScreen(User user) {
        var discount = couponsService.getDiscount(user.getId());
        invoiceService.getBalanceData(user.getId()).thenAccept(balanceData -> {
            var map = new HashMap<>();

            var limitedItemsPurchased = user.getLimitedItemsPurchased();
            for (var group : invoiceGroups) {
                for (var element : group.elements()) {
                    var name = element.getName();
                    var limit = element.getLimit();
                    if (limitedItemsPurchased.getOrDefault(name, 0L) < limit || limit == 0) continue;

                    var purchased = limitedItemsPurchased.containsKey(name);
                    map.put(name, purchased);
                }
            }

            ModTransferManager.get().send(MessageChannel.DONATE_SCREEN_OPEN, user,
                    balanceData.getCrystals() + balanceData.getCoins(), discount, map);
        });
    }

    public InvoiceElement getInvoiceElement(String name) {
        return invoiceElements.get(name);
    }

}
