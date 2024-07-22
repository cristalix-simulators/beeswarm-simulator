package dev.matswuuu.beeswarm.shop.single;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractSingleShop extends AbstractShop {

    Location location;

    public AbstractSingleShop(String name, String localizedName, Location location, int beesRequired) {
        super(name, localizedName, beesRequired);
        this.location = location;
    }

}
