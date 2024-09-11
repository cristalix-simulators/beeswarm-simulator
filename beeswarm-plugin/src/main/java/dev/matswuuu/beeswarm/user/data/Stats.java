package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18N2;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public enum Stats {
    MOB_RESPAWN_TIME("beeswarm.user.stats.mobrespawntime", 1D), // vicious bee
    LOOT_LUCK("beeswarm.user.stats.lootluck", 0D),

    BOND_TREATS("beeswarm.user.stats.bondtreats", 1D),
    BEE_ABILITY_RATE("beeswarm.user.stats.beeabilityrate", 0D),

    CRITICAL_CHANCE("beeswarm.user.stats.criticalchance", 0D),
    CRITICAL_POWER("beeswarm.user.stats.criticalpower", 0D),
    SUPER_CRITICAL_CHANCE("beeswarm.user.stats.supercriticalchance", 0D),
    SUPER_CRITICAL_POWER("beeswarm.user.stats.criticalpower", 0D),

    CONVERT_RATE("beeswarm.user.stats.convertrate", 1D),
    HONEY_PER_POLLEN("beeswarm.user.stats.honeyperpollen", 1D),

    POLLEN("beeswarm.user.stats.pollen", 1D),
    WHITE_POLLEN("beeswarm.user.stats.whitepollen", 1D),
    RED_POLLEN("beeswarm.user.stats.redpollen", 1D),
    BLUE_POLLEN("beeswarm.user.stats.bluepollen", 1D),

    BOMB_POLLEN("beeswarm.user.stats.bombpollen", 1D),
    BEE_POLLEN("beeswarm.user.stats.beepollen", 1D),
    TOOL_POLLEN("beeswarm.user.stats.toolpollen", 1D),

    INSTANT_CONVERSION("beeswarm.user.stats.instantconversion", 0D),
    INSTANT_WHITE_CONVERSION("beeswarm.user.stats.instantwhiteconversion", 0D),
    INSTANT_RED_CONVERSION("beeswarm.user.stats.instantredconversion", 0D),
    INSTANT_BLUE_CONVERSION("beeswarm.user.stats.instantblueconversion", 0D),
    INSTANT_BOMB_CONVERSION("beeswarm.user.stats.instantbombconversion", 0D),

    GOO("beeswarm.user.stats.goo", 1D),
    GOO_CONVERSION("beeswarm.user.stats.gooconversion", 0D),

    MOVE_SPEED("beeswarm.user.stats.movespeed", 0D),
    JUMP_POWER("beeswarm.user.stats.jumppower", 0D),
    DEFENSE("beeswarm.user.stats.defense", 0D),

    BEE_ATTACK("beeswarm.user.stats.beeattack", 1D),
    BEE_COLORLESS_ATTACK("beeswarm.user.stats.beecolorlessattack", 1D),
    BEE_RED_ATTACK("beeswarm.user.stats.beeredattack", 1D),
    BEE_BLUE_ATTACK("beeswarm.user.stats.beeblueattack", 1D),

    CAPACITY_MULTIPLIER("beeswarm.user.stats.capacitymultiplier", 1D),
    WHITE_FIELD_CAPACITY("beeswarm.user.stats.whitefieldcapacity", 1D),
    RED_FIELD_CAPACITY("beeswarm.user.stats.redfieldcapacity", 1D),
    BLUE_FIELD_CAPACITY("beeswarm.user.stats.bluefieldcapacity", 1D),

    CAPACITY(0, false),

    PATCHES_COLLECT(0, false),
    POLLEN_COLLECT(0, false);

    public static final Stats[] VALUES = values();

    String name;
    double defaultValue;
    boolean percentage;

    Stats(String name, double defaultValue) {
        this(name, defaultValue, true);
    }

    Stats(double defaultValue, boolean percentage) {
        this.name = I18N2.STAT_LOCALIZED_NAME_PATTERN.formatted(toString().replace("_", "-").toLowerCase());
        this.defaultValue = defaultValue;
        this.percentage = percentage;
    }

    public int getIndex() {
        return List.of(VALUES).indexOf(this);
    }

    public String getBuffKey(boolean active) {
        if (percentage) return active ? I18N.BEESWARM_BUFF : I18N.BEESWARM_BUFF_INACTIVE;
        else return active ? I18N.BEESWARM_STAT : I18N.BEESWARM_STAT_INACTIVE;
    }

}
