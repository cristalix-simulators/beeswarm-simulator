package dev.matswuuu.beeswarm.shop.configuration.vending.amulet.moon;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.amulet.AbstractAmuletShop;
import dev.matswuuu.beeswarm.shop.configuration.product.amulet.AmuletProduct;
import dev.matswuuu.beeswarm.shop.configuration.vending.VendingShop;
import dev.matswuuu.beeswarm.shop.configuration.zone.ZoneShop;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import ru.cristalix.wada.util.Color;

@Jacksonized
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MoonAmuletShop extends AbstractAmuletShop implements VendingShop {

    double[] size;
    float yaw;

    @Override
    public double[] getSize() {
        return size;
    }

    @Override
    public float getYaw() {
        return yaw;
    }

}
