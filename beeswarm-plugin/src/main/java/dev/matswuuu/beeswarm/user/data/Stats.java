package dev.matswuuu.beeswarm.user.data;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public enum Stats {
    MOB_RESPAWN_TIME("beeswarm.user.stats.mobrespawntime", 1d), // vicious bee
    LOOT_LUCK("beeswarm.user.stats.lootluck", 0d),

    BOND_TREATS("beeswarm.user.stats.bondtreats", 1d),
    BEE_ABILITY_RATE("beeswarm.user.stats.beeabilityrate", 0d),

    CRITICAL_CHANCE("beeswarm.user.stats.criticalchance", 0d),
    CRITICAL_POWER("beeswarm.user.stats.criticalpower", 0d),
    SUPER_CRITICAL_CHANCE("beeswarm.user.stats.supercriticalchance", 0d),
    SUPER_CRITICAL_POWER("beeswarm.user.stats.criticalpower", 0d),

    CONVERT_RATE("beeswarm.user.stats.convertrate", 1d),
    HONEY_PER_POLLEN("beeswarm.user.stats.honeyperpollen", 1d),

    POLLEN("beeswarm.user.stats.pollen", 1d),
    WHITE_POLLEN("beeswarm.user.stats.whitepollen", 1d),
    RED_POLLEN("beeswarm.user.stats.redpollen", 1d),
    BLUE_POLLEN("beeswarm.user.stats.bluepollen", 1d),

    BOMB_POLLEN("beeswarm.user.stats.bombpollen", 1d),
    BEE_POLLEN("beeswarm.user.stats.beepollen", 1d),
    TOOL_POLLEN("beeswarm.user.stats.toolpollen", 1d),

    INSTANT_CONVERSION("beeswarm.user.stats.instantconversion", 0d),
    INSTANT_WHITE_CONVERSION("beeswarm.user.stats.instantwhiteconversion", 0d),
    INSTANT_RED_CONVERSION("beeswarm.user.stats.instantredconversion", 0d),
    INSTANT_BLUE_CONVERSION("beeswarm.user.stats.instantblueconversion", 0d),
    INSTANT_BOMB_CONVERSION("beeswarm.user.stats.instantbombconversion", 0d),

    GOO("beeswarm.user.stats.goo", 1d),
    GOO_CONVERSION("beeswarm.user.stats.gooconversion", 0d),

    MOVE_SPEED("beeswarm.user.stats.movespeed", 0d),
    JUMP_POWER("beeswarm.user.stats.jumppower", 0d),
    DEFENSE("beeswarm.user.stats.defense", 0d),

    BEE_ATTACK("beeswarm.user.stats.beeattack", 1d),
    BEE_COLORLESS_ATTACK("beeswarm.user.stats.beecolorlessattack", 1d),
    BEE_RED_ATTACK("beeswarm.user.stats.beeredattack", 1d),
    BEE_BLUE_ATTACK("beeswarm.user.stats.beeblueattack", 1d),

    CAPACITY_MULTIPLIER("beeswarm.user.stats.capacitymultiplier", 0d),
    WHITE_FIELD_CAPACITY("beeswarm.user.stats.whitefieldcapacity", 1d),
    RED_FIELD_CAPACITY("beeswarm.user.stats.redfieldcapacity", 1d),
    BLUE_FIELD_CAPACITY("beeswarm.user.stats.bluefieldcapacity", 1d);

    public static final Stats[] VALUES = values();

    String name;
    double defaultValue;

    public int getIndex() {
        return List.of(VALUES).indexOf(this);
    }
}
