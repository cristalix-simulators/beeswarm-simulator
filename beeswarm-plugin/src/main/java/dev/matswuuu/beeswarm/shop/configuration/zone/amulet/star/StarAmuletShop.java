package dev.matswuuu.beeswarm.shop.configuration.zone.amulet.star;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.amulet.AbstractAmuletShop;
import dev.matswuuu.beeswarm.shop.configuration.product.amulet.AmuletProduct;
import dev.matswuuu.beeswarm.shop.configuration.zone.ZoneShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import ru.cristalix.wada.util.Color;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StarAmuletShop extends AbstractAmuletShop implements ZoneShop {

    double size;
    String color;

    int giftedBees;

    @Override
    public double getSize() {
        return size;
    }

    @Override
    public Color getColor() {
        var color = Color.getByName(this.color);
        return color == null ? new Color(this.color) : color;
    }

}
