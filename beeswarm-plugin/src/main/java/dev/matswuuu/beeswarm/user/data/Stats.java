package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public enum Stats {
    MOB_RESPAWN_TIME("beeswarm.user.stats.mobrespawntime", 0), // vicious bee
    LOOT_LUCK("beeswarm.user.stats.lootluck", 0),

    BOND_TREATS("beeswarm.user.stats.bondtreats", 1),
    BEE_ABILITY_RATE("beeswarm.user.stats.beeabilityrate", 0),

    CRITICAL_CHANCE("beeswarm.user.stats.criticalchance", 0),
    CRITICAL_POWER("beeswarm.user.stats.criticalpower", 0),
    SUPER_CRITICAL_CHANCE("beeswarm.user.stats.supercriticalchance", 0.01F),
    SUPER_CRITICAL_POWER("beeswarm.user.stats.criticalpower", 0),

    CONVERT_RATE("beeswarm.user.stats.convertrate", 1),
    HONEY_PER_POLLEN("beeswarm.user.stats.honeyperpollen", 1),

    POLLEN("beeswarm.user.stats.pollen", 1),
    WHITE_POLLEN("beeswarm.user.stats.whitepollen", 1),
    RED_POLLEN("beeswarm.user.stats.redpollen", 1),
    BLUE_POLLEN("beeswarm.user.stats.bluepollen", 1),

    BOMB_POLLEN("beeswarm.user.stats.bombpollen", 1),
    BEE_POLLEN("beeswarm.user.stats.beepollen", 1),
    TOOL_POLLEN("beeswarm.user.stats.toolpollen", 1),

    INSTANT_CONVERSION("beeswarm.user.stats.instantconversion", 0),
    INSTANT_WHITE_CONVERSION("beeswarm.user.stats.instantwhiteconversion", 0),
    INSTANT_RED_CONVERSION("beeswarm.user.stats.instantredconversion", 0),
    INSTANT_BLUE_CONVERSION("beeswarm.user.stats.instantblueconversion", 0),
    INSTANT_BOMB_CONVERSION("beeswarm.user.stats.instantbombconversion", 0),

    GOO("beeswarm.user.stats.goo", 1),
    GOO_CONVERSION("beeswarm.user.stats.gooconversion", 0),

    MOVE_SPEED("beeswarm.user.stats.movespeed", 0.15F),
    JUMP_POWER("beeswarm.user.stats.jumppower", 0),
    DEFENSE("beeswarm.user.stats.defense", 0),

    BEE_ATTACK("beeswarm.user.stats.beeattack", 1),
    BEE_COLORLESS_ATTACK("beeswarm.user.stats.beecolorlessattack", 1),
    BEE_RED_ATTACK("beeswarm.user.stats.beeredattack", 1),
    BEE_BLUE_ATTACK("beeswarm.user.stats.beeblueattack", 1),

    CAPACITY_MULTIPLIER("beeswarm.user.stats.capacitymultiplier", 1),
    WHITE_FIELD_CAPACITY("beeswarm.user.stats.whitefieldcapacity", 0),
    RED_FIELD_CAPACITY("beeswarm.user.stats.redfieldcapacity", 0),
    BLUE_FIELD_CAPACITY("beeswarm.user.stats.bluefieldcapacity", 0),

    CAPACITY(0, false),

    PATCHES_COLLECT(0, false),
    POLLEN_COLLECT(0, false),

    SPRINKLER_COUNT(0, false),
    SPRINKLER_RADIUS(0, false),
    SPRINKLER_RATE(0, false);

    public static final Stats[] VALUES = values();

    String name;
    float defaultValue;
    boolean percentage;

    Stats(String name, float defaultValue) {
        this(name, defaultValue, true);
    }

    Stats(float defaultValue, boolean percentage) {
        this.name = I18NPattern.STAT_LOCALIZED_NAME_PATTERN.formatted(toString().replace("_", "-").toLowerCase());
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
