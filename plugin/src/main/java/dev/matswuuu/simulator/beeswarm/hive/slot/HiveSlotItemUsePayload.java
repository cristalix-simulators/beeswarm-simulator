package dev.matswuuu.simulator.beeswarm.hive.slot;

/**
 * The body of {@code bss:slot_item_use}: "put this item into this hive slot". The monolith's
 * {@code dev.matswuuu.beeswarm.message.item.GamePlayerHiveSlotItemUseMessage}, which was the
 * framework's own message type rather than a payload class.
 *
 * <p>The channel is {@link dev.matswuuu.simulator.beeswarm.BssChannel#HIVE_SLOT_ITEM_USE}, frozen at
 * {@code "bss:slot_item_use"} — note the underscores, which no other channel in the class uses. It was
 * {@code MessageChannel.HIVE_SLOT_ITEM_USE} in the monolith and it is not renamed here.
 *
 * <h2>Three of the monolith's five fields, and the two that are not</h2>
 *
 * <ul>
 *   <li><b>{@code gamePlayer} is gone.</b> The platform's {@code PayloadListener} hands the listener
 *       the Bukkit player and resolves the simulator player from it, so a payload carrying the
 *       recipient would be a second, forgeable copy of the same fact.</li>
 *   <li><b>{@code byteBuf} is gone.</b> The monolith carried an {@code AdvancedByteBuf} of trailing
 *       client data into {@code UserUseSlotItemEvent.getData()}, and <b>nothing ever read it</b>: the
 *       event had exactly three listeners — {@code GamePlayerUseEggEventListener},
 *       {@code GamePlayerUseCertainEggEventListener} and {@code GamePlayerUseTreatEventListener} —
 *       and none of them mentions {@code getData}. Carrying opaque bytes no consumer can interpret
 *       would be carrying a field whose meaning nobody can state.</li>
 * </ul>
 *
 * <h2>{@code amount} is a {@code long}, and the two consumers disagree about it</h2>
 *
 * <p>The monolith's {@code AbstractItem.getAmount()} was a {@code long} and
 * {@code BeeService.feed} took a {@code long}. So this is a {@code long}. {@link UseJellyPayload}
 * uses an {@code int}, because the monolith's jelly {@code amount} was one — the same asymmetry,
 * preserved rather than tidied.
 */
public record HiveSlotItemUsePayload(int beeIndex, String itemName, long amount) {
}
