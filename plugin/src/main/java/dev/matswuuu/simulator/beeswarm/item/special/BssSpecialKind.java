package dev.matswuuu.simulator.beeswarm.item.special;

import java.util.Locale;

/**
 * The five kinds of {@link BssSpecialItem}, and the monolith's five
 * {@code AbstractItem.TYPE_MAP} strings collapsed into one enum.
 *
 * <h2>Why one enum and not five classes</h2>
 *
 * <p>The monolith registered each separately — {@code TYPE_MAP.put("gumdrops", Gumdrops.class)},
 * {@code "magic-bean"}, {@code "micro-converter"}, {@code "night-bell"} and
 * {@code "jelly-beans"} (itself <b>commented out</b>, so jelly beans was never even a live type
 * there). On this platform those five strings buy nothing and cost a great deal:
 *
 * <ul>
 *   <li>A type string is read by {@code SimulatorPlayerInventory.getSection}, whose
 *       bytecode is a two-entry {@code lookupswitch} on {@code "aura"} and {@code "pet"} with
 *       {@code default: "other"} — so all five land in {@code other}, identically, and the monolith's
 *       own strings carried no more information than they appear to. Read off the resolved
 *       {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar with {@code javap}.</li>
 *   <li>The inventory limits are per section, and {@code configs/simulator.yml} ships
 *       {@code defaultItemLimit: 50} and no per-type table at all — the monolith's
 *       {@code beeswarm.item.limit} is {@code deferred | later}. So no limit distinguishes five
 *       sections from one.</li>
 *   <li>{@code GameObjectService} keys definitions by {@code GameObjectDefinition#getName()}, so the
 *       five <b>names</b> — {@code gumdrops}, {@code magic-bean}, {@code micro-converter},
 *       {@code night-bell}, {@code jellybeans} — survive untouched, and they are what the shop, the
 *       donate menu and a client address. Nothing reads the section.</li>
 *   <li>One type means one {@code GameObject} class, one definition class, one factory, one
 *       document and one {@code NamedType}. Five types means five of each, and the platform binds
 *       one class at one config prefix — so five would also mean five prefixes and five suppliers
 *       for a family whose members differ only in what happens when they are used.</li>
 * </ul>
 *
 * <p>This is the {@link dev.matswuuu.simulator.beeswarm.item.AmuletKind} shape, and for a stronger
 * reason: seventeen amulets were collapsed into one {@code BssAmulet} with a {@code kind:}, and
 * here five do the same. The difference is that the amulet's files <b>collided</b> on one key and
 * these five do not — the collapse is not a bug fix, it is the platform's one-bean-per-family cost.
 *
 * <h2>What a kind is and is not</h2>
 *
 * <p>It is the <b>behaviour</b> discriminator, and nothing else. It is bound from the YAML as an
 * enum, so a typo is a {@code reload()} failure naming the entry rather than an item nothing can
 * use — the reason {@link BssSpecialItemHandler} can switch on it exhaustively and a new kind
 * cannot be added without the compiler pointing at the switch.
 *
 * <p>It is deliberately not the item's <i>name</i>. {@code gumdrops} is a name and a kind, but
 * {@code magic-bean} is a name whose kind is {@link #MAGIC_BEAN}, and the two are separate concerns:
 * the name is what {@code GameObjectService} and every payload read, and renaming one must not
 * silently retype the other.
 */
public enum BssSpecialKind {

    /**
     * {@code gumdrops}: drop goo on nearby flowers. The monolith's {@code Gumdrops}, whose only
     * listener is {@code GooService.onUserActivateUsableItem}.
     */
    GUMDROPS("gumdrops"),

    /**
     * {@code jelly-beans}: the monolith's {@code JellyBeans}. Its manager's body is
     * <b>commented out</b> at {@code e08774ee} and its {@code beans} list is commented out in
     * {@code jellyBeans.yml}, so the only live behaviour is the on-a-field gate. See
     * {@link BssSpecialItemHandler#useJellyBeans}.
     */
    JELLY_BEANS("jelly-beans"),

    /** {@code magic-bean}: spawn a sprout on the field the player stands in. */
    MAGIC_BEAN("magic-bean"),

    /**
     * {@code micro-converter}: convert the whole pollen bank to honey at
     * {@code HONEY_PER_POLLEN}. The only kind that pays out.
     */
    MICRO_CONVERTER("micro-converter"),

    /** {@code night-bell}: set the world time to noon. */
    NIGHT_BELL("night-bell");

    private final String monolithType;

    BssSpecialKind(String monolithType) {
        this.monolithType = monolithType;
    }

    /**
     * The monolith's {@code AbstractItem.TYPE_MAP} key, which is also this item's shipped
     * {@code name} in all five cases.
     *
     * <p>Recorded rather than derived, because the two differ in two places and a reader comparing
     * this enum against {@code configs/specialItem.yml} would otherwise assume the YAML was
     * inconsistent: {@link #JELLY_BEANS} is {@code jelly-beans} here and its file's entry is
     * {@code jellybeans}, and the monolith's {@code TYPE_MAP} entry for it was commented out
     * entirely.
     */
    public String monolithType() {
        return this.monolithType;
    }

    /**
     * The kind whose {@code type:} in a config is this one, case-insensitively.
     *
     * <p>YAML is written by hand and the monolith's own keys are lower-case, so an upper-case
     * {@code type: GUMDROPS} is accepted rather than being a bind failure over capitalisation. It
     * returns {@code null} for anything else, which is the same contract
     * {@code TypableObject.getObjectType} had in the monolith and the reason a helper exists at
     * all: {@link java.util.Enum#valueOf} throws {@code IllegalArgumentException} and a config
     * loader that lets that escape reports it without the entry that broke.
     */
    public static BssSpecialKind byType(String type) {
        if (type == null) {
            return null;
        }
        for (BssSpecialKind kind : values()) {
            if (kind.monolithType.equals(type.toLowerCase(Locale.ROOT))) {
                return kind;
            }
        }
        return null;
    }

}
