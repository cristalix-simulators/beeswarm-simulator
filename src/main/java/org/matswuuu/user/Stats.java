package org.matswuuu.user;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public enum Stats {
    MOB_RESPAWN_TIME("beeswarm.user.stats.mobrespawntime", 1.0), // vicious bee
    LOOT_LUCK("beeswarm.user.stats.lootluck", 0.0),

    BOND_TREATS("beeswarm.user.stats.bondtreats", 1.0),
    BEE_ABILITY_RATE("beeswarm.user.stats.beeabilityrate", 0.0),

    CRITICAL_CHANCE("beeswarm.user.stats.criticalchance", 0.0),
    CRITICAL_POWER("beeswarm.user.stats.criticalpower", 0.0),
    SUPER_CRITICAL_CHANCE("beeswarm.user.stats.supercriticalchance", 0.0),
    SUPER_CRITICAL_POWER("beeswarm.user.stats.criticalpower", 0.0),

    CONVERT_RATE("beeswarm.user.stats.convertrate", 1.0),
    HONEY_TOKENS("beeswarm.user.stats.honeytokens", 1.0),
    HONEY_PER_POLLEN("beeswarm.user.stats.honeyperpollen", 1.0),

    POLLEN("beeswarm.user.stats.pollen", 1.0),
    WHITE_POLLEN("beeswarm.user.stats.whitepollen", 1.0),
    RED_POLLEN("beeswarm.user.stats.redpollen", 1.0),
    BLUE_POLLEN("beeswarm.user.stats.bluepollen", 1.0),

    BOMB_POLLEN("beeswarm.user.stats.bombpollen", 1.0),
    BEE_POLLEN("beeswarm.user.stats.beepollen", 1.0),
    TOOL_POLLEN("beeswarm.user.stats.toolpollen", 1.0),

    INSTANT_CONVERSION("beeswarm.user.stats.instantconversion", 0.0),
    INSTANT_WHITE_CONVERSION("beeswarm.user.stats.instantwhiteconversion", 0.0),
    INSTANT_RED_CONVERSION("beeswarm.user.stats.instantredconversion", 0.0),
    INSTANT_BLUE_CONVERSION("beeswarm.user.stats.instantblueconversion", 0.0),
    INSTANT_BOMB_CONVERSION("beeswarm.user.stats.instantbombconversion", 0.0),

    GOO("beeswarm.user.stats.goo", 1.0),
    GOO_CONVERSION("beeswarm.user.stats.gooconversion", 0.0),

    MOVE_SPEED("beeswarm.user.stats.movespeed", 0.0),
    JUMP_POWER("beeswarm.user.stats.jumppower", 0.0),
    DEFENSE("beeswarm.user.stats.defense", 0.0),

    BEE_ATTACK("beeswarm.user.stats.beeattack", 1.0),
    BEE_COLORLESS_ATTACK("beeswarm.user.stats.beecolorlessattack", 1.0),
    BEE_RED_ATTACK("beeswarm.user.stats.beeredattack", 1.0),
    BEE_BLUE_ATTACK("beeswarm.user.stats.beeblueattack", 1.0),

    CAPACITY_MULTIPLIER("beeswarm.user.stats.capacitymultiplier", 0.0),
    WHITE_FIELD_CAPACITY("beeswarm.user.stats.whitefieldcapacity", 1.0),
    RED_FIELD_CAPACITY("beeswarm.user.stats.redfieldcapacity", 1.0),
    BLUE_FIELD_CAPACITY("beeswarm.user.stats.bluefieldcapacity", 1.0);

    public static final Stats[] VALUES = values();

    String name;
    double defaultValue;

    public int getIndex() {
        return List.of(VALUES).indexOf(this);
    }
}
