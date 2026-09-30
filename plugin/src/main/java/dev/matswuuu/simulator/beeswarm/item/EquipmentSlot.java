package dev.matswuuu.simulator.beeswarm.item;

/**
 * The slots a Beeswarm item can be equipped in. Six constants: the tool, the amulet and the four
 * armour slots, which is every slot a ported item occupies. {@code SPRINKLER} is still absent,
 * and an enum constant with no item behind it is a lie the compiler cannot catch — the same rule
 * {@code GameServices} states for its own components. Add a constant in the slice that ports its
 * item.
 *
 * <p>Replaces the monolith's {@code EquipmentKey}, which had twelve constants —
 * {@code HAT BAG BELT BOOTS TOOL SPRINKLER} plus six amulets — and is <b>deliberately not
 * ported</b> in that shape:
 *
 * <ul>
 *   <li>The monolith's constants each carried a hardcoded inventory slot id, and seven of those
 *       ids were already wrong: {@code SPRINKLER} was {@code 337} and so were all six amulets —
 *       {@code ANT_AMULET SHELL_AMULET MOON_AMULET KING_BEETLE_AMULET VICIOUS_AMULET
 *       STAR_AMULET} — the same value as {@code Amulet.getItemId()}'s bare {@code 337}. A player
 *       wears one amulet <em>and</em> places one sprinkler, so seven slots sharing one id is not
 *       a redundancy, it is a defect: the second one placed would displace the first.
 *       <b>That collision is deliberately not reproduced, because this enum carries no id at
 *       all.</b> {@code AMULET} and a future {@code SPRINKLER} are two constants and therefore
 *       two entries of the equipment map, whatever the client chooses to draw them in. The id is
 *       a client inventory-slot index in a 1.12 protocol, it is not a slot <em>kind</em>, and it
 *       belongs with the inventory payload the wave that needs it builds. <b>Do not add an id
 *       here.</b></li>
 *   <li>{@code HAT(302) BAG(303) BELT(304) BOOTS(305)} were the only four that were both
 *       distinct and correct, and they are the four a {@code BssArmor} can name. {@code TOOL(269)}
 *       joins them; the other seven do not.</li>
 *   <li><b>The monolith's six amulet constants become one.</b> They were six kinds — ant, shell,
 *       moon, king-beetle, vicious and star — and each got a slot, so the monolith could hold six
 *       worn amulets at once and {@code AmuletMap} keyed the worn ones by {@code EquipmentKey}.
 *       Here there is one worn amulet, and the kind is data on {@link AmuletKind} instead of a
 *       slot: it is a property of the <em>definition</em> (which of the five bronze/silver/gold/
 *       diamond/emerald tiers an entry is) and of the instance, not a place a thing goes. Six
 *       constants would have meant {@code BssEquipment} and the equipment map answering a question
 *       no caller asks. <b>The narrowing is deliberate and it is not free</b> — a player wearing
 *       an ant amulet and a star amulet at the same time is a behaviour the monolith had and this
 *       does not, and {@link BssAmulet}'s javadoc says what the cost is where a reader who cares
 *       will find it.</li>
 * </ul>
 *
 * <p>The platform has no equipment concept at all — {@code SimulatorPlayerInventory} has
 * sections, per-item limits and a {@code Multimap<String, GameObject>}, but nothing that says
 * "this one is worn in that slot". So the map that pairs a slot with an item name lives on
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory}, which already
 * documented that as its purpose, and the operations live on {@link BssEquipment}. This enum is
 * the key type of both.
 *
 * <h2>The names are a persisted wire format</h2>
 *
 * <p>{@code BeeSwarmPlayerDocument.equipment} is a {@code Map<EquipmentSlot, String>}, so a
 * constant's name is a JSON key in every stored player's document. Renaming or removing one is
 * a data migration, not a refactor, and {@code BssItemWiringTest.theEquipmentMapBindsFromJsonBySlotName}
 * pins the shape. The four armour names are additionally the YAML value of an armour entry's
 * {@code slot:}, where Jackson resolves them by name and an unknown one is a bind failure — see
 * {@link BssArmor} for why that is the guarantee a per-entry field gives.
 */
public enum EquipmentSlot {

    /**
     * The tool. The monolith read {@code Tool} as an {@code EquipableItem} whose constructor set
     * {@code part = EquipmentKey.TOOL}, so a tool's slot was never data in {@code tool.yml} — it
     * was a property of the type, and it is the same property here.
     */
    TOOL,

    /**
     * The one worn amulet. The monolith's six amulet {@code EquipmentKey}s all carried the
     * inventory slot id {@code 337}, shared with {@code SPRINKLER}; see the class javadoc for why
     * that collision cannot exist here and why six constants became one.
     *
     * <p>Final on every amulet rather than a per-entry field, for {@link BssTool}'s reason: an
     * amulet <em>is</em> the amulet slot. {@link AmuletKind} is the part that is data.
     */
    AMULET,

    /**
     * Head armour. The monolith's {@code EquipmentKey.HAT(302)}, and the slot of 9 of the 34
     * armour pieces. <b>Data, not a constant</b> — see {@link BssArmor}.
     */
    HAT,

    /**
     * The container armour: the piece that grants {@code CAPACITY}. The monolith's
     * {@code EquipmentKey.BAG(303)}, and the slot of the most armour pieces there are, 13.
     */
    BAG,

    /**
     * Belt armour, which in the monolith also granted {@code LOOT_LUCK} and
     * {@code CAPACITY_MULTIPLIER}. The monolith's {@code EquipmentKey.BELT(304)}; 6 pieces.
     */
    BELT,

    /**
     * Foot armour. The monolith's {@code EquipmentKey.BOOTS(305)}; 6 pieces.
     */
    BOOTS;

    /**
     * Whether an item of this slot is <b>armour</b>, which is the same question as whether the
     * slot may be claimed by {@link BssArmor}.
     *
     * <p>An exhaustive {@code switch} rather than {@code this != TOOL}, on purpose. The
     * {@code !=} version was true through the tool slice and quietly wrong the day
     * {@code AMULET} arrived, so it is stated as the switch it always should have been: adding a
     * constant to this enum now fails to compile until someone has said whether the new slot is
     * an armour slot. Both non-armour cases are named rather than folded, because the two are not
     * interchangeable — {@code AMULET} can never be declared by an {@link ArmorDefinition} and
     * {@code BssArmorConfig} rejects it for the same reason it rejects {@link #TOOL}, while the
     * equipment map treats both identically.
     *
     * <p>Consumed by {@code BssArmorConfig.getDefinitions()}, which rejects an armour declaring a
     * non-armour slot by name at registration, so a config that does it is a boot failure rather
     * than a hat competing with a net for one slot.
     */
    public boolean isArmor() {
        return switch (this) {
            case HAT, BAG, BELT, BOOTS -> true;
            case TOOL, AMULET -> false;
        };
    }

}
