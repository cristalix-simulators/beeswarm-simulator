package dev.matswuuu.beeswarm.shop.configuration.zone;

import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.shop.configuration.AmuletShop;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.zone.ZoneShop;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StarAmuletShop extends Shop<ShopProduct> implements AmuletShop, ZoneShop {

    double size;
    String color;

    int giftedBees;

    @Override
    public double getSize() {
        return size;
    }

    @Override
    public Color getColor() {
        var color = Palette.getByName(this.color);
        return color == null ? new Color(this.color) : color;
    }

}
