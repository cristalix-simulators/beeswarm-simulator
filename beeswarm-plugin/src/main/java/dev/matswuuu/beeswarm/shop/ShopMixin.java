package dev.matswuuu.beeswarm.shop;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.beeswarm.data.stat.CountableStat;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.ProgressiveStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.shop.configuration.HiveSlotShop;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.vending.BasicEggVendingShop;
import dev.matswuuu.beeswarm.shop.configuration.vending.MoonAmuletShop;
import dev.matswuuu.beeswarm.shop.configuration.vending.TicketVendingShop;
import dev.matswuuu.beeswarm.shop.configuration.vending.VendingShopImpl;
import dev.matswuuu.beeswarm.shop.configuration.zone.StarAmuletShop;
import org.springframework.boot.jackson.JsonMixin;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", defaultImpl = Shop.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = VendingShopImpl.class, name = "vending"),
        @JsonSubTypes.Type(value = HiveSlotShop.class, name = "hive-slot"),
        @JsonSubTypes.Type(value = BasicEggVendingShop.class, name = "basic-egg"),
        @JsonSubTypes.Type(value = MoonAmuletShop.class, name = "moon-amulet"),
        @JsonSubTypes.Type(value = StarAmuletShop.class, name = "star-amulet"),
        @JsonSubTypes.Type(value = TicketVendingShop.class, name = "ticket"),
})
@JsonMixin(Shop.class)
public abstract class ShopMixin {

}
