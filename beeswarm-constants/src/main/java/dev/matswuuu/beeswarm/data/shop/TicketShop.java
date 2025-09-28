package dev.matswuuu.beeswarm.data.shop;

import lombok.val;

import java.math.BigInteger;

public interface TicketShop {

    static long getHoneyPrice(long start, long step, long amount) {
        val startBig = BigInteger.valueOf(start);
        val stepBig = BigInteger.valueOf(step);
        val amountBig = BigInteger.valueOf(amount);

        // (n - 1) * step
        val part1 = amountBig.subtract(BigInteger.ONE).multiply(stepBig);
        // 2 * start
        val part2 = startBig.multiply(BigInteger.valueOf(2));
        // (2 * start + (n - 1) * step)
        val inner = part2.add(part1);
        // amount * inner
        val numerator = amountBig.multiply(inner);
        // divide by 2
        val result = numerator.divide(BigInteger.valueOf(2));

        return result.min(BigInteger.valueOf(Long.MAX_VALUE)).longValue();
    }

    static long getHoneyPrice(long start, long step, long from, long amount) {
        return getHoneyPrice(start, step, from + amount) - getHoneyPrice(start, step, from);
    }

    long getStart();

    long getStep();

    default long getHoneyPrice(long from, long amount) {
        val start = getStart();
        val step = getStep();
        return getHoneyPrice(start, step, from, amount);
    }

}
