package dev.matswuuu.beeswarm.configuration.shop.amulet;

import dev.matswuuu.beeswarm.configuration.shop.ZoneShop;
import dev.matswuuu.beeswarm.shop.AbstractShopItemData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;
import ru.cristalix.wada.util.Color;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StarAmuletShop extends AmuletShop implements ZoneShop {

    Location location;
    double size;
    String color;

    @Override
    public Location getLocation() {
        return location;
    }

    @Override
    public double getSize() {
        return size;
    }

    @Override
    public Color getColor() {
        return Color.getByName(color);
    }

    @Override
    public AbstractShopItemData getItem(String itemName) {
        return null;
    }

}
