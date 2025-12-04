package dev.matswuuu.beeswarm.util;

import dev.matswuuu.beeswarm.data.entity.bee.BeeData;
import dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData;
import dev.matswuuu.beeswarm.data.entity.bee.EntityBee;
import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@UtilityClass
public class BeeUtil {

    public static final int MAX_LEVEL = 44;

    public static final TreeMap<Long, Integer> BOND_PER_LEVEL = new TreeMap<>();

    static {
        BOND_PER_LEVEL.put(0L, 1);

        var base = 10D;
        var factor = 2.7;
        for (var i = 1; i < MAX_LEVEL; i++) {
            var bond = base * Math.pow(factor, i - 1);
            bond = Math.round(bond);
            bond = bond < 0 ? Long.MAX_VALUE : bond;
            BOND_PER_LEVEL.put((long) bond, i + 1);
        }
    }

    public static final double GATHER = 0.1;
    public static final double GATHER_GIFTED = 0.25;
    public static final double PRODUCTION = 2;
    public static final double PRODUCTION_GIFTED = 0.5;
    public static final double DAMAGE = 0.05;
    public static final double DAMAGE_GIFTED = 0.5;
    public static final double SPEED = 0.04;
    public static final double SPEED_GIFTED = 0.08;

    public int getBeeLevel(long bond) {
        val entry = BOND_PER_LEVEL.floorEntry(bond);
        return entry == null ? MAX_LEVEL : entry.getValue();
    }

    public long getNextBond(long bond) {
        val next = BOND_PER_LEVEL.higherKey(bond);
        return next == null ? Long.MAX_VALUE : next;
    }

    public int getAmount(int level, boolean gifted, int value,
                         double percent, double giftedPercent) {
        var v = value * (1 + percent * level);
        if (gifted) v *= (1 + giftedPercent);
        return (int) v;
    }

    public int getAmount(EntityBee bee, int value,
                         double percent, double giftedPercent) {
        return getAmount(bee.getLevel(), bee.isGifted(), value, percent, giftedPercent);
    }

    public int getGather(EntityBee bee, int gatherAmount) {
        return getAmount(bee, gatherAmount, GATHER, GATHER_GIFTED);
    }

    public int getProduction(EntityBee bee, int productionAmount) {
        return getAmount(bee, productionAmount, PRODUCTION, PRODUCTION_GIFTED);
    }

    public int getDamage(EntityBee bee, int damage) {
        return getAmount(bee, damage, DAMAGE, DAMAGE_GIFTED);
    }

    public float getSpeed(int level, boolean gifted) {
        return EntityBee.DEFAULT_SPEED + level / (gifted ? 700F : 900F);
    }

    public float getSpeed(EntityBee bee) {
        return getSpeed(bee.getLevel(), bee.isGifted());
    }

    public long getTotalGifted(Collection<BeeData> bees) {
        return bees.stream()
                .filter(Objects::nonNull)
                .filter(BeeData::isGifted)
                .count();
    }

    public int getMinLevel(Collection<BeeData> bees) {
        return bees.stream()
                .filter(Objects::nonNull)
                .mapToInt(BeeData::getLevel)
                .min()
                .orElse(1);
    }

    public int getMaxLevel(Collection<BeeData> bees) {
        return bees.stream()
                .filter(Objects::nonNull)
                .mapToInt(BeeData::getLevel)
                .max()
                .orElse(1);
    }

    public double getAverageLevel(Collection<BeeData> bees) {
        return bees.stream()
                .filter(Objects::nonNull)
                .mapToInt(BeeData::getLevel)
                .average()
                .orElse(1);
    }

    public String getDominatingColor(List<BeeData> beeList, Map<String, BeeTypeData> typeDataMap) {
        return beeList.stream()
                .filter(Objects::nonNull)
                .map(bee -> typeDataMap.get(bee.getName()))
                .map(v -> v.getColor().getLocalizedName())
                .collect(Collectors.toMap(color -> color, color -> 1, Integer::sum)).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("?");
    }

    public int getTotal(List<BeeData> bees,
                        Map<String, BeeTypeData> typeDataMap,
                        Function<BeeTypeData, Integer> extraction,
                        double percent,
                        double giftedPercent) {
        var total = 0;
        for (val bee : bees) {
            if (bee == null) continue;
            var beeData = typeDataMap.get(bee.getName());
            val value = extraction.apply(beeData);
            total += BeeUtil.getAmount(bee.getLevel(), bee.isGifted(), value, percent, giftedPercent);
        }
        return total;
    }

}
