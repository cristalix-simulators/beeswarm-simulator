package dev.matswuuu.beeswarm.payload.shop;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Map;

@Builder
@Value
public class OpenTicketShopMenuPayload {

    String shopName;
    ShopProduct product;
    long start;
    long step;

//    Map<String, AbstractItem> playerItems;
    double playerHoney;
//    boolean limitReached;
    long count;

}
