package dev.matswuuu.beeswarm.shop.configuration.npc;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.product.Product;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class NpcShopImpl extends Shop<Product> {

}
