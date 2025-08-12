package dev.matswuuu.beeswarm.shop.configuration.vending;

import gg.cristalix.wada.math.V3;

public interface VendingShop {

    double[] getSize();

    float getYaw();

    default V3 getVector() {
        var size = getSize();
        return new V3(size[0], size[1], size[2]);
    }


}
