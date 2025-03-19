package dev.matswuuu.beeswarm.shop.configuration.amulet;

import dev.matswuuu.beeswarm.shop.configuration.ZoneShop;
import lombok.AccessLevel;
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

    int giftedBees;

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
        var color = Color.getByName(this.color);
        return color == null ? new Color(this.color) : color;
    }

}
