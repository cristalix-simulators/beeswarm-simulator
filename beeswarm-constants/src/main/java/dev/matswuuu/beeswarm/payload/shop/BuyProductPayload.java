package dev.matswuuu.beeswarm.payload.shop;

import lombok.Value;

@Value
public class BuyProductPayload {

    String shopName;
    String productId;
    long amount;

}
