package dev.matswuuu.beeswarm.shop.configuration.npc;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.product.Product;
import dev.matswuuu.sprukkit.library.configuration.wada.npc.FlexibleNpcProperties;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NpcShopImpl extends Shop<Product> implements NpcShop {

    FlexibleNpcProperties npcProperties;

    @Override
    public FlexibleNpcProperties getNpcProperties() {
        return npcProperties;
    }

}
