package dev.matswuuu.beeswarm.invoice;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.coupons.ICouponsService;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InvoiceManager {

    IInvoiceService invoiceService;
    ICouponsService couponsService;
    List<InvoiceGroup> invoiceGroups;
    Map<String, InvoiceElement> invoiceElements;

    private String getDiscountPriceText(UUID playerId, int price) {
        var discount = couponsService.getDiscount(playerId);

        if (discount > 0) {
            var crystalDiscount = couponsService.priceWithDiscountInt(playerId, price);
            return "§7§m%s§r §a%s §c§l-%s%%".formatted(price, crystalDiscount, discount);
        }

        return String.valueOf(price);
    }


    public void loadScreen(User user) {
        ModTransferManager.get().send(ModTransferChannel.DONATE_SCREEN_LOAD, user, invoiceGroups);
        openDonateScreen(user);
    }

    public void openDonateScreen(User user) {
        var discount = couponsService.getDiscount(user.getId());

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
                    balanceData.getCrystals() + balanceData.getCoins(), discount, map);
        });
    }

    public InvoiceElement getInvoiceElement(String name) {
        return invoiceElements.get(name);
    }

}
