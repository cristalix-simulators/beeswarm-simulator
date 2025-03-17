package dev.matswuuu.beeswarm.shop.small.vending;

import dev.matswuuu.beeswarm.shop.small.AbstractSmallShop;
import dev.matswuuu.beeswarm.shop.small.SmallShopItemData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.util.Vector;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VendingShop<T extends SmallShopItemData> extends AbstractSmallShop<T> {

    double[] size;
    float yaw;

    public Vector getSize() {
        return new Vector(size[0], size[1], size[2]);
    }

}
