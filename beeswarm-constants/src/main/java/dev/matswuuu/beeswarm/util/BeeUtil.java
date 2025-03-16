package dev.matswuuu.beeswarm.util;

import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;

import java.util.TreeMap;

@UtilityClass
public class BeeUtil {

    private static final TreeMap<Long, Integer> BOND_PER_LEVEL = new TreeMap<>();
    static  {
        BOND_PER_LEVEL.put(0L, 1);

        var base = 10D;
        var factor = 2.8;
        for (var i = 1; i <= 50; i++) {
            val bond = base * Math.pow(factor, i - 1);
            BOND_PER_LEVEL.put(Math.round(bond), i);
        }
    }

    public static final double GATHER = 0.1;
    public static final double PRODUCTION = 2.5;
    public static final double DAMAGE = 0.05;

    public int getBeeLevel(long bond) {
        return BOND_PER_LEVEL.floorEntry(bond).getValue();
    }

    public long getNextBond(long bond) {
        val next = BOND_PER_LEVEL.higherKey(bond);
        return next == null ? Long.MAX_VALUE : next;
    }

    public int getAmount(int level, int value, double percent) {
        return (int) (value * (1 + percent * level));
    }

    public int getGather(int level, int value) {
        return getAmount(level, value, GATHER);
    }

    public int getProduction(int level, int value) {
        return getAmount(level, value, PRODUCTION);
    }

    public int getDamage(int level, int value) {
        return getAmount(level, value, DAMAGE);
    }

}
