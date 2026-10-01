package dev.matswuuu.simulator.beeswarm.item.egg;

import java.util.Locale;

/**
 * The two kinds of {@link BssEgg}, and the monolith's two {@code AbstractItem.TYPE_MAP} keys
 * collapsed into one enum.
 *
 * <p>The monolith registered both separately — {@code TYPE_MAP.put("egg", Egg.class)} in
 * {@code ItemConfiguration} and {@code TYPE_MAP.put("certain-egg", CertainEgg.class)} in
 * {@code CertainEggConfiguration} — and they are one enum here for the same reason
 * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialKind} is one enum:
 * {@code SimulatorPlayerInventory.getSection} is a two-entry {@code lookupswitch} on {@code "aura"}
 * and {@code "pet"} with {@code default: "other"} (javap, resolved plugin jar), so both kinds land in
 * {@code other} identically and the monolith's own strings carried no more information than they
 * appear to. {@code configs/simulator.yml} ships {@code defaultItemLimit: 50} and no per-type table,
 * so no limit distinguishes two sections from one.
 *
 * <p><b>What one kind means is not a cosmetic merge.</b> A {@link #RANDOM} egg names a
 * {@link dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity} and rolls a bee type of it;
 * a {@link #CERTAIN} egg names one {@code beeType} string and hatches exactly that. They are the
 * monolith's {@code Egg} and {@code CertainEgg}, which were separate classes because the second is
 * the output of a config-time generator and the first is declared in a file — see
 * {@link BssCertainEggConfig} for how the generator survives on this platform.
 *
 * <p>The two payload fields are mutually exclusive, and the compiler cannot say so: a
 * {@link BssEggDefinition} is bound from YAML, so a {@code RANDOM} entry carrying a {@code beeType}
 * binds and validates. {@link BssEggHatchService} is where the mismatch is caught, and it catches it
 * by refusing rather than by throwing — see its class comment for why.
 */
public enum BssEggKind {

    /**
     * {@code egg}: the monolith's {@code Egg}, declared in {@code item/egg.yml} with a {@code rarity}
     * and no other payload. Hatches a uniformly random bee type of that rarity — the monolith's
     * {@code EggManager.getRandomBeeType(Rarity)}, reached as {@code egg._getRarity()}.
     */
    RANDOM("egg"),

    /**
     * {@code certain-egg}: the monolith's {@code CertainEgg}, which no file declared and
     * {@code CertainEggConfiguration} generated one per bee type. Hatches exactly the bee type it
     * names.
     */
    CERTAIN("certain-egg");

    private final String monolithType;

    BssEggKind(String monolithType) {
        this.monolithType = monolithType;
    }

    /**
     * The monolith's {@code AbstractItem.TYPE_MAP} key for this kind.
     *
     * <p>Recorded rather than derived, because on this platform it is <b>not</b> any section string:
     * {@link BssEgg#TYPE} is the single {@code "egg"} both kinds are registered under, and
     * {@link #CERTAIN}'s {@code "certain-egg"} is only the monolith's lookup key. The distinction
     * matters because the two are easy to conflate and the answer is not "the same string" — see
     * {@link BssEgg#TYPE}.
     */
    public String monolithType() {
        return this.monolithType;
    }

    /**
     * The kind whose {@code type:} is this one, case-insensitively — the same
     * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialKind#byType} contract, kept
     * because YAML is hand-written and the monolith's keys were lower-case.
     *
     * @return {@code null} for anything else, rather than throwing, so a caller reports the entry
     *         that broke instead of a bare {@code IllegalArgumentException}
     */
    public static BssEggKind byType(String type) {
        if (type == null) {
            return null;
        }
        for (BssEggKind kind : values()) {
            if (kind.monolithType.equals(type.toLowerCase(Locale.ROOT))) {
                return kind;
            }
        }
        return null;
    }

}