package dev.matswuuu.simulator.beeswarm.item;

/**
 * The slots a Beeswarm item can be equipped in. <b>{@link #TOOL} is the only constant</b>, and that
 * is the whole of this slice: it exists to prove the equipment map with one slot rather than to
 * model the monolith's twelve.
 *
 * <p>Replaces the monolith's {@code EquipmentKey}, which had twelve constants —
 * {@code HAT BAG BELT BOOTS TOOL SPRINKLER} plus six amulets — and is <b>deliberately not
 * ported</b> in that shape. Two reasons, and both are the reason this enum is smaller:
 *
 * <ul>
 *   <li>The other eleven are Wave 2's remaining work, and an enum constant with no item behind it
 *       is a lie the compiler cannot catch — the same rule {@code GameServices} states for its
 *       own components. Add a constant in the slice that ports its item.</li>
 *   <li>The monolith's constants each carried a hardcoded inventory slot id, and three of those
 *       ids were already wrong: {@code SPRINKLER} was {@code 337} and so were all six amulets,
 *       the same value as {@code Amulet.getItemId()}'s bare {@code 337}. That id is a client
 *       inventory-slot index in a 1.12 protocol, it is not a slot <em>kind</em>, and it belongs
 *       with the inventory payload the wave that needs it builds. <b>Do not add an id here.</b></li>
 * </ul>
 *
 * <p>The platform has no equipment concept at all — {@code SimulatorPlayerInventory} has
 * sections, per-item limits and a {@code Multimap<String, GameObject>}, but nothing that says
 * "this one is worn in that slot". So the map that pairs a slot with an item name lives on
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory}, which already
 * documented that as its purpose, and the operations live on {@link BssEquipment}. This enum is
 * the key type of both.
 */
public enum EquipmentSlot {

    /**
     * The tool. The monolith read {@code Tool} as an {@code EquipableItem} whose constructor set
     * {@code part = EquipmentKey.TOOL}, so a tool's slot was never data in {@code tool.yml} — it
     * was a property of the type, and it is the same property here.
     */
    TOOL

}
