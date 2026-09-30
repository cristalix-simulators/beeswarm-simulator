package dev.matswuuu.simulator.beeswarm.item;

/**
 * The five amulet <em>kinds</em>, and the answer to what the monolith spent six
 * {@code EquipmentKey} constants on.
 *
 * <p>The monolith declared {@code ANT_AMULET SHELL_AMULET MOON_AMULET KING_BEETLE_AMULET
 * VICIOUS_AMULET STAR_AMULET} — six slots, so a player could wear six amulets at once and
 * {@code AmuletMap} keyed the worn ones by {@code EquipmentKey}. Each constant also carried the
 * inventory slot id {@code 337}, the same id as {@code SPRINKLER}, which is why a player could not
 * wear an amulet and place a sprinkler at the same time. {@link EquipmentSlot} has no id and one
 * {@code AMULET} constant; this enum carries what is left of the six, which is the part that is
 * genuinely a property of the thing rather than of the place it goes.
 *
 * <h2>Why an enum and not the {@code _AMULET} names</h2>
 *
 * <p>It is the same reasoning {@link EquipmentSlot} and {@code PollenColor} already use here: the
 * vocabulary is closed, the server branches on it, and a {@code String} would be a second place for
 * the same word to live. The monolith's constants were {@code ANT_AMULET} and friends because the
 * enum they lived in was {@code EquipmentKey}; the suffix said "and this one is a slot", which was
 * the false part.
 *
 * <h2>{@link #VICIOUS} is not here, and that is the point</h2>
 *
 * <p>The monolith had {@code VICIOUS_AMULET} and shipped no definition for it — no
 * {@code beeswarm/amulet/vicious.yml}, and none of the seventeen entries in the five files that
 * exist names that key. Porting it would be a constant nothing can name, which is the same lie
 * {@code EquipmentSlot}'s class javadoc refuses for a slot, and the wave that adds an actual
 * vicious amulet adds the constant in the same commit as the entry that uses it.
 *
 * <p><b>The names are a persisted wire format.</b> {@code AmuletDefinition.kind} is a YAML value
 * Jackson resolves by name — {@code kind: HEAD} is a bind failure at {@code reload()}, a boot
 * failure — and {@code BssAmuletDocument.kind} is the enum written by name into every stored
 * player's document. Renaming one is a data migration.
 *
 * @see EquipmentSlot#AMULET
 * @see BssAmulet#getKind()
 */
public enum AmuletKind {

    /** Five tiers: {@code bronze-ant-amulet} … {@code emerald-ant-amulet}. */
    ANT,

    /** Five tiers, plus the shell's {@code buffsAmount} ladder of 2/2/3/3/4. */
    SHELL,

    /** One amulet, {@code moon-amulet}, and {@code MoonAmuletStatHandler}'s capacity walk. */
    MOON,

    /** One amulet, {@code king-beetle-amulet}, the only one with three buff ranges. */
    KING_BEETLE,

    /** Five tiers, plus {@code buffsAmount} 2/3/4/5/6 and the guaranteed
     * {@code CAPACITY_MULTIPLIER}. */
    STAR

}
