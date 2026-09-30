package dev.matswuuu.simulator.beeswarm.item;

/**
 * The slots a Beeswarm item can be equipped in. Five constants: the tool and the four armour
 * slots, which is every slot a ported item occupies. {@code SPRINKLER} and the six amulets are
 * still absent, and an enum constant with no item behind it is a lie the compiler cannot catch
 * — the same rule {@code GameServices} states for its own components. Add a constant in the
 * slice that ports its item.
 *
 * <p>Replaces the monolith's {@code EquipmentKey}, which had twelve constants —
 * {@code HAT BAG BELT BOOTS TOOL SPRINKLER} plus six amulets — and is <b>deliberately not
 * ported</b> in that shape:
 *
 * <ul>
 *   <li>The monolith's constants each carried a hardcoded inventory slot id, and three of those
 *       ids were already wrong: {@code SPRINKLER} was {@code 337} and so were all six amulets,
 *       the same value as {@code Amulet.getItemId()}'s bare {@code 337}. That id is a client
 *       inventory-slot index in a 1.12 protocol, it is not a slot <em>kind</em>, and it belongs
 *       with the inventory payload the wave that needs it builds. <b>Do not add an id here.</b></li>
 *   <li>{@code HAT(302) BAG(303) BELT(304) BOOTS(305)} were the only four that were both
 *       distinct and correct, and they are the four a {@code BssArmor} can name. {@code TOOL(269)}
 *       joins them; the other seven do not.</li>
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
     * {@code !=} version is true today and quietly wrong the day {@code SPRINKLER} or an amulet
     * arrives, and it would stay green: a sprinkler would be accepted by every check that asks
     * "is this an armour slot". Adding a constant to this enum then fails to compile here, which
     * is the point — the answer has to be given deliberately.
     *
     * <p>Consumed by {@code BssArmorConfig.getDefinitions()}, which rejects an armour declaring
     * {@link #TOOL} by name at registration, so a config that does it is a boot failure rather
     * than a hat competing with a net for one slot.
     */
    public boolean isArmor() {
        return switch (this) {
            case HAT, BAG, BELT, BOOTS -> true;
            case TOOL -> false;
        };
    }

}
