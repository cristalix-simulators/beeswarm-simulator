package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.simulator.game.GameObject;

import java.util.Collections;
import java.util.List;

/**
 * The body of {@code bss:slot-menu-open}: one hive slot, the bee in it, and the items the client may
 * put into it. The monolith's
 * {@code dev.matswuuu.beeswarm.hive.slot.payload.HiveSlotMenuOpenPayload}, sent by
 * {@link HiveSlotMenu#open} on every open and after every item use.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#HIVE_SLOT_MENU_OPEN} is
 * {@code "bss:slot-menu-open"}, declared in the frozen {@code commons} module before this slice
 * existed. The monolith's {@code MessageChannel.HIVE_SLOT_MENU_OPEN} is the same string.
 * {@code BssChannel} is byte-for-byte unchanged by this slice and still declares exactly 101
 * channels; {@code HiveSlotWiringTest.theFrozenChannelListIsUnchangedAtOneHundredAndOne} is the pin.
 *
 * <h2>Who reads this: not the client, and that is Wave 3</h2>
 *
 * <p>The {@code mod} module is a twelve-line entrypoint that sends and receives nothing, so this
 * payload has no consumer yet. It is ported anyway for the reason {@code TokensRemovePayload} and
 * {@code AntChallengeDataUpdatePayload} were: <b>a record is the whole client contract</b>, the send
 * is a real call on the platform's {@code MessageService}, and a menu that arrives with no server
 * half is the half that cannot be written later against a guess. {@link HiveSlotMenu} is also the
 * refresh step at the end of both use listeners, so the call site exists whether or not the client
 * does.
 *
 * <h2>{@code items} is {@code List<GameObject>}, and the platform has no {@code AbstractItem}</h2>
 *
 * <p>The monolith's payload held {@code List<AbstractItem>}, its own base class. Here
 * {@link dev.matswuuu.simulator.beeswarm.item.egg.BssEgg},
 * {@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly} and
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreat} each implement
 * {@link GameObject} directly and share nothing else — there is no beeswarm item base, because
 * {@code dev.matswuuu.simulator.beeswarm.item.BssItem} is the base of the four <em>equipment</em>
 * families (tool, armour, amulet, sprinkler) and the consumables deliberately sit outside it. So
 * {@code GameObject} is the widest type that says what the list is.
 *
 * <p><b>These are the live instances, and Jackson serialises them whole.</b> That was checked
 * rather than assumed: a record holding a {@code BssEgg} and a {@code BssTreat} through a plain
 * {@code ObjectMapper} produces the item's own fields, including its {@code quantity} as a nested
 * {@code BigNumber} and its {@code extraDescription}. Nothing throws. A partial DTO would have been
 * an invention of the client's contract, so the objects go as they are.
 *
 * <p>Copied into an unmodifiable list rather than aliased, for {@code TokensRemovePayload}'s reason:
 * the monolith's Lombok {@code @Value} held the caller's list, and {@link HiveSlotMenu} builds a
 * fresh one per send anyway, so the copy costs nothing and pins that a caller cannot mutate a sent
 * payload.
 */
public record HiveSlotMenuOpenPayload(int beeIndex,
                                      HiveSlotBeeData beeData,
                                      HiveSlotBeeTypeData beeTypeData,
                                      List<GameObject> items) {

    public HiveSlotMenuOpenPayload {
        items = items == null ? List.of()
                : Collections.unmodifiableList(List.copyOf(items));
    }

}
