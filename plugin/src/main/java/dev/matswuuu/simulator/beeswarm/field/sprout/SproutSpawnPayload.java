package dev.matswuuu.simulator.beeswarm.field.sprout;

/**
 * The body of {@code bss:sprout-spawn}: the four things a client needs to draw one sprout and its
 * label.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#SPROUT_SPAWN} is {@code "bss:sprout-spawn"},
 * declared in the frozen {@code commons} module before this slice existed, and
 * {@link SproutService#sendSpawn} sends on it verbatim. The monolith's constant was
 * {@code MessageChannel.SPROUT_SPAWN}, the same string. {@code BssChannel} is byte-for-byte
 * unchanged by this slice.
 *
 * <h2>Four of the monolith's eight arguments survived, and both absences are named</h2>
 *
 * <p>The monolith's {@code SproutService.sendInfo} sent:
 *
 * <pre>{@code
 *     ModTransferManager.get().send(MessageChannel.SPROUT_SPAWN, player,
 *             field.getName(),
 *             field.getWorld(),
 *             sprout.getWorldText().getUuid(),
 *             I18NPattern.SPROUT_LOCALIZED_NAME_PATTERN.formatted(sprout.getName()),
 *             (int) sprout.getHealth(),
 *             sprout.getRemoveTime(),
 *             sprout.getConstruction().getVectors());
 * }</pre>
 *
 * <p>Carried: the field name, the kind, {@code (int) health} and {@code removeTime}. Dropped, and
 * each for the same underlying reason — this platform cannot compute it:
 *
 * <ul>
 *   <li><b>{@code field.getWorld()}</b> is still derivable but there is no single "the world" to
 *       name. Every field this port ships declares {@code world: 'apiary'}, so the id is one
 *       {@link dev.matswuuu.simulator.beeswarm.field.FieldArea} read away — and the monolith's
 *       {@code getWorld()} was a field-level accessor this port's {@link
 *       dev.matswuuu.simulator.beeswarm.field.Field} does not carry. A client that knows the field
 *       name already knows the world, since {@code configs/field.yml} is one flat catalogue.</li>
 *   <li><b>{@code worldText.getUuid()} and {@code construction.getVectors()}</b> were a Wada world
 *       hologram and the block offsets of a Wada {@code uniqueBoundingBoxes} entry (the seven names
 *       in the monolith's {@code sprout/sprout-structure.yml}). That world-object registry does not
 *       exist on this platform — it is the same absent geometry {@code configs/field.yml}'s header
 *       records for the sixteen fields' own midpoints — and inventing a box here would be inventing
 *       geometry, which the 20-step grid rule in {@code FieldService} is a test <em>about</em>.</li>
 * </ul>
 *
 * <h2>What remains is what makes the server-side rule testable</h2>
 *
 * <p>{@link SproutService#sendSpawn} is the whole of the monolith's
 * {@code SproutSpawnClientEventListener}, which looped the online players and called
 * {@code sendInfo}. A spawn therefore sends this to every online player, and a test can assert the
 * exact numbers without a client — the four components are the whole state a sprout has at the
 * instant it appears.
 *
 * <h2>The client listener is not ported, and the shape is already the server's</h2>
 *
 * <p>{@code beeswarm-mod-mob}'s {@code SproutSpawnMessageListener} read this. There is no
 * {@code mod} code in this port, so there is nothing to port <em>to</em> — and when a client
 * arrives it will read this record, because a {@code record} with four components is exactly what a
 * Jackson payload class is. The same position {@link
 * dev.matswuuu.simulator.beeswarm.token.TokensRemovePayload} is in.
 *
 * @param field      the field's name, so a client can match the sprout to the field it draws
 * @param sprout     the kind, a {@link SproutName} constant
 * @param health     pollen needed to pop it. The monolith narrowed with {@code (int)}, kept here
 * @param removeTime wall-clock millis at which it disappears unfilled
 */
public record SproutSpawnPayload(String field, String sprout, int health, long removeTime) {
}
