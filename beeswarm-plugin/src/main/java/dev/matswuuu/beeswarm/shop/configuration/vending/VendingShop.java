package dev.matswuuu.beeswarm.shop.configuration.vending;

import org.bukkit.util.Vector;

public interface VendingShop {

    double[] getSize();

    float getYaw();

    default Vector getVector() {
        var size = getSize();
        return new Vector(size[0], size[1], size[2]);
    }


}
