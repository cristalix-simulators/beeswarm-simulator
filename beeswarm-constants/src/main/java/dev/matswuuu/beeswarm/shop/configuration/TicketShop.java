package dev.matswuuu.beeswarm.shop.configuration;

import lombok.val;

public interface TicketShop {

    long getStart();

    long getStep();

    default long getHoneyPrice(long amount) {
        val start = getStart();
        val step = getStep();
        return (long) ((amount / 2D) * (2 * start + (amount - 1) * step));
    }

    default long getHoneyPrice(long from, long amount) {
        return getHoneyPrice(from + amount) - getHoneyPrice(from);
    }

}
