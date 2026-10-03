package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The flower-mutation half of {@link FieldService}: adding a flower, removing one, and the batch and
 * player-shaped lookups the monolith's abilities and quest providers read.
 *
 * <p><b>These methods were dropped by the Wave 1 port and this class is why that mattered.</b> The
 * port's own "left out" note listed them as absent, and the consequence it recorded was that the
 * flower set was <em>effectively immutable after construction</em> — which it was, because
 * {@code expand} is the only writer of either map and it runs once. So the monolith's
 * flower-tornado ability had no way to lift a flower's value, and the ability classes here are
 * config and arithmetic with no listener.
 *
 * <h2>Which of the monolith's dropped methods had real callers, and which did not</h2>
 *
 * <p>Established by grep over {@code e08774ee}, not by reading the port's list, because the list was
 * incomplete — that is the finding this slice started from.
 *
 * <table border="1">
 *   <caption>the monolith's dropped methods, by caller</caption>
 *   <tr><th>method</th><th>callers in the monolith</th><th>here</th></tr>
 *   <tr><td>{@code addFlowerBlock}</td>
 *       <td>{@code GamePlayerCollectTsunamiTokenEventListener}:42,80 — <b>live</b></td><td>ported</td></tr>
 *   <tr><td>{@code removeFlowerBlock}</td>
 *       <td>the same listener, :79 — <b>live</b></td><td>ported</td></tr>
 *   <tr><td>{@code getFlowerBlocks(Collection&lt;Block&gt;)}</td>
 *       <td>{@code TriangulationManagerImpl}:162 — <b>live</b></td><td>ported</td></tr>
 *   <tr><td>{@code getField(GamePlayer)}</td>
 *       <td>four: beamstorm, {@code ServerBeeAbilityHandler}, jelly beans, sprinkler placement —
 *           <b>live</b></td><td>ported</td></tr>
 *   <tr><td>{@code getOpenFields(User)}</td>
 *       <td>two quest requirement providers — <b>live</b></td>
 *       <td>ported; the {@code int} overload already existed and is what it delegates to</td></tr>
 *   <tr><td>{@code getField(Player)}</td>
 *       <td>none directly; it is the delegate {@code getField(GamePlayer)} was built on</td>
 *       <td>ported, because that delegate needs it</td></tr>
 *   <tr><td>{@code getField(Block)}</td><td><b>none</b> — dead</td><td>named on
 *       {@link FieldService#getField(FlowerBlock)}, not ported</td></tr>
 *   <tr><td>{@code isFlower(Location)}</td><td><b>none</b> — dead; both callers pass a {@code Block}</td>
 *       <td>named on {@link FieldService#isFlower(Block)}, not ported</td></tr>
 * </table>
 *
 * <p>Three further monolith methods were dropped and are <b>not</b> in the port's list either:
 * {@code getFlowerBlocks0(Collection<Location>)} and {@code verifyOnField(User)} were live but are
 * superseded here — {@code FlameService} walks its own disc, and every {@code verifyOnField} caller
 * now asks its own question — and {@code getArea(Location, int)} is live but its shape comes from
 * {@code BlockUtils.getVolume}, which is {@code sprukkit} and not in the monolith tree at all.
 * {@link FieldService}'s class comment names all three.
 */
class FieldServiceFlowerMutationTest {

    private static final String WORLD = "test-world";

    /** A radius-1 disc at {@code (x, 64, 0)}, so two fields at different x do not overlap. */
    private static Field field(String name, int beesRequired, double x) {
        return new Field(name, beesRequired, 0, FieldColor.WHITE,
                Map.of(PollenColor.WHITE, 100.0), new FieldArea(WORLD, new V3(x, 64, 0), 1, 0));
    }

    private static FieldService serviceOver(Field... fields) {
        return new FieldService(TestWorldIds.NAMED, List.of(fields));
    }

    private static Location location(double x, double y, double z) {
        World world = mock(World.class);
        when(world.getName()).thenReturn(WORLD);
        return new Location(world, x, y, z);
    }

    private static Block blockAt(double x, double y, double z) {
        // The Location is built FIRST: Location's own world is a mock whose getName() is stubbed,
        // and a when(...) inside another when(...)'s argument is an unfinished stubbing.
        Location where = location(x, y, z);
        Block block = mock(Block.class);
        when(block.getLocation()).thenReturn(where);
        return block;
    }

    // ---------------------------------------------------------------- add / remove

    /**
     * A flower added after construction is findable at its position <em>and</em> in its field's list.
     *
     * <p>Two halves because the monolith's {@code addFlowerBlock} had two:
     * {@code flowerBlockMap.put(getKey(flowerBlock), flowerBlock)} and
     * {@code getField(flowerBlock).getArea().add(flowerBlock)}. A one-sided implementation is the
     * half-updated state this port must not be able to produce — a flower occupying a block with no
     * field holding it, or held by a field and reachable from nowhere.
     */
    @Test
    void anAddedFlowerIsInBothThePositionMapAndItsFieldsList() {
        FieldService service = serviceOver(field("sunflower", 0, 0));
        FlowerBlock existing = service.getFlowerBlock(location(0, 64, 0));
        assertEquals(5, service.getFlowerBlocks().size(), "a radius-1 disc at height 0 is 5 blocks");

        // A block no field covers, planted by an ability rather than by expansion.
        FlowerBlock planted = new FlowerBlock("sunflower", new FieldPosition(WORLD, 500, 64, 500),
                PollenColor.RED, 42.0);
        service.addFlowerBlock(planted);

        assertSame(planted, service.getFlowerBlock(location(500, 64, 500)),
                "and it is now at its position, which is what the whole mutation API is for");
        assertTrue(service.getField("sunflower").getFlowers().contains(planted),
                "and in its field's own list, so a collection that walks the field rather than the "
                        + "position map finds it too");
        assertEquals(6, service.getFlowerBlocks().size());
        assertEquals(6, service.getField("sunflower").getFlowers().size());
        assertSame(service.getField("sunflower"), service.getField(planted),
                "and it resolves to a field, which is the third thing getField(FlowerBlock) is read "
                        + "for");
        assertNotSame(existing, planted, "two distinct instances: the added flower did not replace one");
    }

    /**
     * Removal takes it out of both places, and the block it held is free again.
     *
     * <p>The round trip of the test above: same two halves, same two assertions, and the block it
     * occupied answers {@code null} afterwards — which is what makes this a <em>mutation</em> API
     * rather than a second way to build a field.
     */
    @Test
    void aRemovedFlowerIsInNeitherThePositionMapNorItsFieldsList() {
        FieldService service = serviceOver(field("sunflower", 0, 0));
        FlowerBlock existing = service.getFlowerBlock(location(0, 64, 0));

        service.removeFlowerBlock(existing);

        assertNull(service.getFlowerBlock(location(0, 64, 0)),
                "the block is free again, so something can be planted there");
        assertFalse(service.getField("sunflower").getFlowers().contains(existing),
                "and the field no longer claims to be made of it - the half that leaves a flower in "
                        + "getFlowers() with nothing at its position is exactly the half-updated "
                        + "state the monolith's two-sided bookkeeping existed to prevent");
        assertEquals(4, service.getFlowerBlocks().size());
        assertEquals(4, service.getField("sunflower").getFlowers().size());
    }

    /**
     * Add, remove, add again — the shape the flower-tornado ability uses, twice per second for the
     * duration of the effect.
     *
     * <p>The monolith lifted a flower's value by putting a different block at its position and
     * putting the original back, so its own listener called
     * {@code removeFlowerBlock(flowerBlock); addFlowerBlock(tsunamiBlock);} and later the same pair
     * in reverse. If remove were not idempotent with respect to the list, the second pass would
     * either throw or leave the original in the list twice.
     */
    @Test
    void aFlowerCanBeSwappedOutAndBackAgain() {
        FieldService service = serviceOver(field("sunflower", 0, 0));
        Field sunflower = service.getField("sunflower");
        FlowerBlock original = service.getFlowerBlock(location(0, 64, 0));
        FlowerBlock replacement = new FlowerBlock("sunflower", original.getPosition(),
                PollenColor.BLUE, 99.0);

        service.removeFlowerBlock(original);
        service.addFlowerBlock(replacement);
        assertSame(replacement, service.getFlowerBlock(location(0, 64, 0)));
        assertFalse(sunflower.getFlowers().contains(original));

        service.removeFlowerBlock(replacement);
        service.addFlowerBlock(original);
        assertSame(original, service.getFlowerBlock(location(0, 64, 0)),
                "the original is back where it started, and the set is unchanged in size");
        assertEquals(5, service.getFlowerBlocks().size());
        assertEquals(5, sunflower.getFlowers().size());
        assertEquals(1, countIdentity(sunflower.getFlowers(), original),
                "and it appears exactly once: a remove that missed would leave two");
    }

    /**
     * A flower whose field this service does not hold is refused, not dereferenced.
     *
     * <p>The monolith did {@code getField(flowerBlock).getArea().add(flowerBlock)}, which throws a
     * bare {@link NullPointerException} on an unknown field name — and the field name is copied off
     * whatever instance the caller had, so "a flower of a field that is not in the catalogue" is a
     * reachable input, not a theoretical one.
     */
    @Test
    void aFlowerOfAnUnknownFieldIsRefusedWithItsName() {
        FieldService service = serviceOver(field("sunflower", 0, 0));
        FlowerBlock orphan = new FlowerBlock("atlantis", new FieldPosition(WORLD, 500, 64, 500),
                PollenColor.RED, 1.0);

        IllegalArgumentException added = assertThrows(IllegalArgumentException.class,
                () -> service.addFlowerBlock(orphan));
        assertTrue(added.getMessage().contains("'atlantis'"), added.getMessage());
        assertNull(service.getFlowerBlock(location(500, 64, 500)),
                "and it was not half-added: a refusal that had already written the map would leave "
                        + "a flower in the world with no field holding it");

        IllegalArgumentException removed = assertThrows(IllegalArgumentException.class,
                () -> service.removeFlowerBlock(orphan));
        assertTrue(removed.getMessage().contains("'atlantis'"), removed.getMessage());

        assertThrows(IllegalArgumentException.class, () -> service.addFlowerBlock(null));
        assertThrows(IllegalArgumentException.class, () -> service.removeFlowerBlock(null));
    }

    // ---------------------------------------------------------------- batch lookup

    /**
     * {@code getFlowerBlocks(Collection<Block>)}: the flowers under a set of blocks, in encounter
     * order and without duplicates.
     *
     * <p>The monolith's {@code blocks.stream().map(this::getFlowerBlock).filter(Objects::nonNull)
     * .collect(Collectors.toSet())}. The filter is the load-bearing half — a triangle that clips the
     * edge of a field must collect from the flowers it actually covers — and the set is the other
     * half, because {@code WorldUtil.getTriangleBlocks} can name one block twice and a double
     * collection would pay for it.
     */
    @Test
    void aBatchOfBlocksResolvesToItsFlowersAndSkipsTheRest() {
        FieldService service = serviceOver(field("sunflower", 0, 0));

        // (0,64,0) and (1,64,0) are both in a radius-1 disc; (500,64,500) is in no field.
        Collection<FlowerBlock> flowers = service.getFlowerBlocks(
                List.of(blockAt(0, 64, 0), blockAt(500, 64, 500), blockAt(1, 64, 0)));

        assertEquals(List.of(service.getFlowerBlock(location(0, 64, 0)),
                        service.getFlowerBlock(location(1, 64, 0))),
                List.copyOf(flowers),
                "two flowers, in the order the blocks were given, and the block in no field "
                        + "contributed nothing rather than a null");
        assertEquals(5, service.getFlowerBlocks().size(), "and the lookup changed nothing");
    }

    @Test
    void aRepeatedBlockIsCollectedFromOnce() {
        FieldService service = serviceOver(field("sunflower", 0, 0));
        Block twice = blockAt(0, 64, 0);

        Collection<FlowerBlock> flowers = service.getFlowerBlocks(List.of(twice, twice));

        assertEquals(1, flowers.size(),
                "FlowerBlock has no equals, so this de-duplicates by identity - which is the only "
                        + "thing that can work here, and is why the monolith collected into a Set");
        assertSame(service.getFlowerBlock(location(0, 64, 0)), flowers.iterator().next());
    }

    @Test
    void anEmptyOrNullBatchIsAnEmptyAnswerRatherThanAThrow() {
        FieldService service = serviceOver(field("sunflower", 0, 0));

        assertTrue(service.getFlowerBlocks(List.of()).isEmpty());
        assertTrue(service.getFlowerBlocks(Set.of()).isEmpty());
        assertTrue(service.getFlowerBlocks((Collection<Block>) null).isEmpty());
        // Arrays.asList, not List.of: List.of rejects a null element itself, which would throw here
        // rather than reach the method. The monolith's filter(Objects::nonNull) was on the RESULT,
        // so it could not absorb a null BLOCK - absorbing it here is what keeps the method total.
        assertTrue(service.getFlowerBlocks(Arrays.asList((Block) null, blockAt(0, 64, 0))).size() == 1,
                "a null element alongside a real block contributes only the real one");
    }

    // ---------------------------------------------------------------- player-shaped lookups

    /**
     * {@code getField(GamePlayer)} — the monolith's, and its first live caller: the beamstorm token
     * listener refuses a token whose player is off-field.
     */
    @Test
    void aPlayerResolvesToTheFieldTheyAreStandingIn() {
        FieldService service = serviceOver(field("sunflower", 0, 0), field("rose", 10, 500));
        Field sunflower = service.getField("sunflower");

        assertSame(sunflower, service.getField(playerAt(location(0, 64, 0))),
                "a player standing on a flower is on that field");
        assertSame(sunflower, service.getField(playerAt(location(-1, 64, 0))),
                "and anywhere else inside it - (-1, 64, 0) is the edge block of the radius-1 disc");
        assertNull(service.getField(playerAt(location(500, 64, 500))),
                "a player standing on no flower is on no field, which is what the beamstorm listener "
                        + "tests for and what the monolith returned");
        assertNull(service.getField(playerAt((Location) null)),
                "a player with no resolved location is the same answer, not a throw");
        assertNull(service.getField((BeeSwarmPlayer) null));
    }

    /**
     * The gate is the player's <b>bee count</b>, and the count is the one
     * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} applies.
     *
     * <p>The monolith's {@code getOpenFields(User)} read {@code gamePlayer.getBees().getAmount()},
     * which was {@code getNotNullBees().size()}. Two of its callers — the field-pollen and goo quest
     * requirement providers — scaled a requirement by how many fields a player may collect in, so if
     * this counted something else the requirement and the gate it is checked against would disagree.
     */
    @Test
    void openFieldsForAPlayerAreTheOnesTheirBeeCountOpens() {
        FieldService service = serviceOver(field("sunflower", 0, 0), field("rose", 5, 500),
                field("mountain", 20, 900));

        assertEquals(List.of("sunflower"), names(service.getOpenFields(playerWithBees(0))));
        assertEquals(List.of("sunflower", "rose"), names(service.getOpenFields(playerWithBees(5))),
                "exactly the required count opens the field");
        assertEquals(3, service.getOpenFields(playerWithBees(20)).size());
        assertEquals(List.of(), names(service.getOpenFields((BeeSwarmPlayer) null)),
                "a null player opens nothing rather than throwing - the two quest providers treat "
                        + "'no fields' as a requirement of zero");
        assertEquals(names(service.getOpenFields(5)), names(service.getOpenFields(playerWithBees(5))),
                "and the player overload is exactly the int overload on the same number, so the two "
                        + "cannot drift");
    }

    // ---------------------------------------------------------------- helpers

    private static List<String> names(Collection<Field> fields) {
        return fields.stream().map(Field::getName).toList();
    }

    private static int countIdentity(Collection<FlowerBlock> flowers, FlowerBlock wanted) {
        int count = 0;
        for (FlowerBlock flower : flowers) {
            if (flower == wanted) {
                count++;
            }
        }
        return count;
    }

    /** A {@link BeeSwarmPlayer} whose Bukkit player stands at {@code where}. */
    private static BeeSwarmPlayer playerAt(Location where) {
        Player bukkit = mock(Player.class);
        when(bukkit.getLocation()).thenReturn(where);
        BeeSwarmPlayer player = mock(BeeSwarmPlayer.class);
        when(player.getPlayer()).thenReturn(bukkit);
        return player;
    }

    /** A {@link BeeSwarmPlayer} owning exactly {@code count} bees. */
    private static BeeSwarmPlayer playerWithBees(int count) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(UUID.nameUUIDFromBytes(
                ("bees-" + count).getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        for (int i = 0; i < count; i++) {
            player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        }
        return player;
    }

}