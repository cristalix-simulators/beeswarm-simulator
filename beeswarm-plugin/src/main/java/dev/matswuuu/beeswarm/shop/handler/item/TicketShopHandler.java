package dev.matswuuu.beeswarm.shop.handler.item;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.payload.shop.OpenTicketShopMenuPayload;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.vending.TicketVendingShop;
import dev.matswuuu.beeswarm.shop.handler.ShopHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TicketShopHandler implements ShopHandler<TicketVendingShop> {

    private static final String KEY = "ticket-shop";

    BeeSwarmGamePlayerService playerService;
    DescriptionService descriptionService;
    MessageService messageService;

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof TicketVendingShop;
    }

    @Override
    public void open(User gamePlayer, TicketVendingShop shop) {
        var product = shop.getItems().getFirst();
        var itemName = product.getItemName();
        var payload = OpenTicketShopMenuPayload.builder()
                .shopName(shop.getName())
                .product(product.customize(v -> v.setCharacteristics(descriptionService.getListJsonDescription(itemName))))
                .start(shop.getStart())
                .step(shop.getStep())
                .playerHoney(gamePlayer.getHoney())
                .count(gamePlayer.getLimitedItemsPurchased().getOrDefault(KEY, 0L))
                .build();
        messageService.send(gamePlayer.getPlayer(), MessageChannel.TICKET_SHOP_OPEN,
                payload, JsonMessageSerializer.class);
    }

    @Override
    public void buy(User gamePlayer, TicketVendingShop shop, ShopProduct product, long amount) {
        var limitedItems = gamePlayer.getLimitedItemsPurchased();
        var purchased = limitedItems.getOrDefault(KEY, 0L);
        var totalPrice = shop.getHoneyPrice(purchased, amount);

        if (gamePlayer.getHoney() < totalPrice) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_SHOP_NOTENOUGHHONEY);
            return;
        }

        limitedItems.merge(KEY, amount, Long::sum);
        playerService.addHoney(gamePlayer, -totalPrice);
        playerService.addItem(gamePlayer, ItemName.TICKET, amount);
    }

}
