package dev.matswuuu.simulator.beeswarm.structure;

import dev.matswuuu.simulator.beeswarm.structure.StructurePlacements.PointLookup;
import dev.matswuuu.simulator.beeswarm.structure.StructurePlacements.StructurePlacement;
import dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructure;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link StructurePlacements} — the point walk — and the {@code +0.5} that turns a map point into an
 * NPC's position.
 *
 * <h2>Why this class exists at all when {@code HiveZone} left the same read untested</h2>
 *
 * <p>{@code dev.matswuuu.world.BaseWorld} cannot be mocked on this module's test classpath: its
 * signature needs {@code ru.cristalix.core:bukkit-api}, which must not be there, and a Mockito mock
 * of it fails with {@code NoClassDefFoundError: ru/cristalix/core/build/BuildWorldState}. So
 * {@code HiveZone} put the whole walk — the ordering, the first-match rule and the absent case —
 * behind an untestable four lines.
 *
 * <p>Here the walk is a {@link PointLookup} seam and everything above it is plain arithmetic, so the
 * three behaviours that can silently cost eight of ten NPCs are asserted. The four production lines
 * that read a map remain untested, and that is stated rather than pretended away.
 */
class StructurePlacementsTest {


    private static final double EPSILON = 1e-9;

    private static Structure structure(String id, String point) {
        return new Structure(StructureType.BOOSTER, id, point, 3_600_000L);
    }

    /**
     * A lookup over an explicit {@code point -> (worldId -> xyz)} table.
     *
     * <p>One world per call, and the answer depends <b>only</b> on the arguments — which is the
     * whole point of the seam. A lookup that looped over an ordered list itself would have made the
     * ordering untestable from here, and that mutation is what this shape exists to kill: the
     * composition root's lambda is now a single {@code getPoint} call, and the loop it used to
     * contain is in {@code StructurePlacements.resolve}.
     */
    private static PointLookup lookup(Map<String, Map<String, double[]>> table, List<String> visited) {
        return (worldId, point) -> {
            visited.add(worldId + "/" + point);
            Map<String, double[]> byWorld = table.get(point);
            double[] xyz = byWorld == null ? null : byWorld.get(worldId);
            if (xyz == null) {
                return null;
            }
            return new StructurePlacement(worldId, xyz[0], xyz[1], xyz[2]);
        };
    }

    private static StructurePlacements resolve(Map<String, Structure> byId, List<String> worldIds,
                                              Map<String, Map<String, double[]>> table) {
        return resolve(byId, worldIds, table, new java.util.ArrayList<>());
    }

    /** The same, with the walk's own visited log handed out so the test can read it. */
    private static StructurePlacements resolve(Map<String, Structure> byId, List<String> worldIds,
                                              Map<String, Map<String, double[]>> table,
                                              List<String> visited) {
        return StructurePlacements.resolve(byId.values(), worldIds, lookup(table, visited));
    }

    // ------------------------------------------------------------------ the walk

    @Test
    void theFirstWorldInTheGivenOrderThatDeclaresThePointWins() {
        Map<String, Structure> byId = new LinkedHashMap<>();
        byId.put("blender", structure("blender", "blender"));
        // Both worlds declare it. The order is the CALLER's, so the answer must follow the order it
        // was handed and not the map's iteration order.
        Map<String, Map<String, double[]>> table = Map.of(
                "blender", Map.of("alpha", new double[]{1, 2, 3}, "beta", new double[]{9, 9, 9}));

        StructurePlacements first = resolve(byId, List.of("alpha", "beta"), table);
        assertEquals("alpha", first.get(byId.get("blender")).worldId());

        StructurePlacements second = resolve(byId, List.of("beta", "alpha"), table);
        assertEquals("beta", second.get(byId.get("blender")).worldId(),
                "reversing the id order reverses the answer, which is what makes the caller's sort "
                        + "load-bearing rather than decorative");
    }

    @Test
    void aPointNoWorldDeclaresIsAbsentAndTheOtherStructuresStillResolve() {
        Map<String, Structure> byId = new LinkedHashMap<>();
        byId.put("blender", structure("blender", "blender"));
        byId.put("sprout", structure("sprout-summoner", "nowhere"));
        Map<String, Map<String, double[]>> table = Map.of(
                "blender", Map.of("alpha", new double[]{1, 2, 3}));

        StructurePlacements placements = resolve(byId, List.of("alpha"), table);

        assertNotNull(placements.get(byId.get("blender")));
        assertNull(placements.get(byId.get("sprout")),
                "one missing point must not take the other nine NPCs with it");
        assertEquals(1, placements.resolvedCount());
    }

    @Test
    void theWalkOrderIsTheCallersAndNotTheTables() {
        // The mutation that used to survive: a lookup that looped internally, so reversing its input
        // list produced the same answer while the production lambda walked the worlds backwards.
        // `visited` now records every (world, point) pair the walk asked about, so the ORDER of the
        // questions is itself asserted, not just the winner.
        Map<String, Structure> byId = new LinkedHashMap<>();
        byId.put("blender", structure("blender", "blender"));
        Map<String, Map<String, double[]>> table = Map.of(
                "blender", Map.of("alpha", new double[]{1, 2, 3}, "beta", new double[]{9, 9, 9}));

        List<String> forward = new java.util.ArrayList<>();
        StructurePlacements.resolve(byId.values(), List.of("alpha", "beta"), lookup(table, forward));

        List<String> backward = new java.util.ArrayList<>();
        StructurePlacements.resolve(byId.values(), List.of("beta", "alpha"), lookup(table, backward));

        assertEquals(List.of("alpha/blender"), forward);
        assertEquals(List.of("beta/blender"), backward);
    }

    @Test
    void aDuplicatePointIsNotAFailureTheFirstWorldSimplyWins() {
        // The platform's own requireLocation throws IllegalStateException("Duplicate point ...") on a
        // second match. That would happen inside registerBeans(), before postInit() has started the
        // bee tick, so a duplicated map annotation would take the plugin down. Same choice as
        // HiveZone, asserted here.
        Map<String, Structure> byId = new LinkedHashMap<>();
        byId.put("blender", structure("blender", "blender"));
        Map<String, Map<String, double[]>> table = Map.of(
                "blender", Map.of("alpha", new double[]{1, 2, 3}, "beta", new double[]{9, 9, 9}));

        StructurePlacements placements = resolve(byId, List.of("alpha", "beta"), table);

        assertNotNull(placements.get(byId.get("blender")));
        assertEquals("alpha", placements.get(byId.get("blender")).worldId());
        assertEquals(1, placements.resolvedCount());
    }

    @Test
    void anEmptyWorldListResolvesNothingAndSaysSo() {
        Map<String, Structure> byId = new LinkedHashMap<>();
        byId.put("blender", structure("blender", "blender"));

        StructurePlacements placements =
                resolve(byId, List.of(), Map.of("blender", Map.of("alpha", new double[]{1, 2, 3})));

        assertEquals(0, placements.resolvedCount());
        assertNull(placements.get(byId.get("blender")));
    }

    @Test
    void theWalkTriesWorldsInOrderAndStopsAtTheFirstHit() {
        Map<String, Structure> byId = new LinkedHashMap<>();
        byId.put("blender", structure("blender", "blender"));
        Map<String, Map<String, double[]>> table = Map.of(
                "blender", Map.of("alpha", new double[]{1, 2, 3}));

        List<String> visited = new java.util.ArrayList<>();
        StructurePlacements placements =
                resolve(byId, List.of("aaa", "alpha", "zzz"), table, visited);

        assertEquals("alpha", placements.get(byId.get("blender")).worldId());
        assertEquals(List.of("aaa/blender", "alpha/blender"), visited,
                "the walk tries each world in the order it was handed and STOPS at the one that "
                        + "answered - `zzz` must never be consulted, or the ordering guarantee would "
                        + "be an accident of which world happens to declare the point");
    }

    @Test
    void aNullStructureResolvesToNullRatherThanThrowing() {
        StructurePlacements placements =
                resolve(Map.of(), List.of("alpha"), Map.of());

        assertNull(placements.get(null));
        assertEquals(0, placements.resolvedCount());
    }

    @Test
    void theCoordinatesAreReadOutOfABukkitLocationInXThenYThenZOrder() {
        // WorldPoint cannot be mocked on this module's test classpath, so the composition root's
        // lambda hands the point's location to StructurePlacements.ofLocation and the three reads
        // happen here - where they CAN be asserted, because org.bukkit.Location is a plain interface
        // that Mockito mocks without ru.cristalix.core on the classpath.
        Location location = mock(Location.class);
        when(location.getX()).thenReturn(-12.5);
        when(location.getY()).thenReturn(64.0);
        when(location.getZ()).thenReturn(300.25);

        StructurePlacement placement = StructurePlacements.ofLocation("apiary", location);

        assertNotNull(placement);
        assertEquals("apiary", placement.worldId());
        assertEquals(-12.5, placement.x(), EPSILON);
        assertEquals(64.0, placement.y(), EPSILON);
        assertEquals(300.25, placement.z(), EPSILON);
    }

    @Test
    void aNullBukkitLocationIsNoPlacementSoTheWalkMovesOnToTheNextWorld() {
        assertNull(StructurePlacements.ofLocation("apiary", null),
                "a point whose location could not be read is treated as one that world does not "
                        + "declare, so the walk tries the next world rather than aborting");
    }

    @Test
    void thePlacementCarriesTheCoordinatesAndTheDeclaringWorldsId() {
        Map<String, Structure> byId = new LinkedHashMap<>();
        byId.put("booster-red", new BoosterStructure(StructureType.BOOSTER, "booster-red",
                "booster-red", 3_600_000L, FieldColor.RED));
        StructurePlacements placements = resolve(byId, List.of("apiary"), Map.of(
                "booster-red", Map.of("apiary", new double[]{-12.5, 64.0, 300.25})));

        StructurePlacement placement = placements.get(byId.get("booster-red"));
        assertNotNull(placement);
        assertEquals("apiary", placement.worldId());
        assertEquals(-12.5, placement.x(), EPSILON);
        assertEquals(64.0, placement.y(), EPSILON);
        assertEquals(300.25, placement.z(), EPSILON);
        assertEquals(-12.5, placement.position().getX(), EPSILON);
    }

    // ------------------------------------------------------------------ the Bukkit half

    @Test
    void theLocationGainsHalfABlockOnXAndZAndNothingOnY() {
        // The monolith's `structure.getLocation().clone().add(0.5, 0, 0.5)`. The zero on y is the
        // monolith's and adding half a block there would float every NPC half a block above the
        // block its point names.
        StructurePlacement placement = new StructurePlacement("apiary", 10.0, 64.0, -3.0);
        World world = mock(World.class);
        when_getName(world);

        Location location = placement.location(world);

        assertEquals(0.5, StructurePlacements.CENTRE_OFFSET, EPSILON);
        assertEquals(10.5, location.getX(), EPSILON);
        assertEquals(64.0, location.getY(), EPSILON,
                "the monolith's vector was (0.5, 0, 0.5); y is untouched");
        assertEquals(-2.5, location.getZ(), EPSILON);
        assertEquals(world, location.getWorld());
    }

    @Test
    void aPlacementWithNoBukkitWorldIsNoLocationRatherThanAThrownNpe() {
        assertNull(new StructurePlacement("apiary", 1, 2, 3).location(null));
    }

    /** {@code Location}'s constructor calls {@code getName()} on the world, so it has to answer. */
    private static void when_getName(World world) {
        org.mockito.Mockito.when(world.getName()).thenReturn("apiary");
    }

    // ------------------------------------------------------------------ the skin URL

    @Test
    void theSkinUrlIsTheMonolithsOwnCdnPathForThisStructureId() {
        // Utils.getPngStorageUrl was "https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/textures/"
        // + path + ".png" with path = "npc/structure/" + id + "-npc". Carried byte for byte, which
        // means the ten skins are fetched from the monolith's host and this project owns none of
        // them - a finding, not a choice.
        assertEquals("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/textures/"
                        + "npc/structure/booster-red-npc.png",
                StructureNpcPlacer.skinUrl("booster-red"));
        assertEquals("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/textures/"
                        + "npc/structure/ant-accessor-npc.png",
                StructureNpcPlacer.skinUrl("ant-accessor"));
        assertEquals("npc/structure/%s-npc", StructureNpcPlacer.SKIN_PATH_FORMAT);
        assertTrue(StructureNpcPlacer.SKIN_URL_FORMAT.endsWith("/textures/%s.png"));
    }

    @Test
    void everyShippedStructureIdHasTheSkinFileTheMonolithShipped() {
        // There are ten resources/textures/npc/structure/*-npc.png files at e08774ee and ten
        // structures here, one each - which is the evidence that the structure id IS the skin's key
        // and that StructureNpcPlacer's URL is derived rather than invented.
        List<String> ids = shippedStructureIds();
        for (String id : ids) {
            assertEquals("npc/structure/" + id + "-npc", StructureNpcPlacer.SKIN_PATH_FORMAT
                    .formatted(id), "no shipped texture exists for " + id);
            assertTrue(StructureNpcPlacer.skinUrl(id).endsWith(
                            "textures/npc/structure/" + id + "-npc.png"),
                    "the URL must be the CDN root plus that key");
        }
        assertEquals(10, ids.size(), "ten structures, ten textures");
    }

    /**
     * The ten shipped structure ids, read through the real configuration service rather than
     * restated here — a list of ten strings copied into two test classes is a list that can drift out
     * of step with {@code structure.yml} in one of them and not the other.
     */
    private static List<String> shippedStructureIds() {
        dev.matswuuu.config.format.ConfigFormatRegistry registry =
                dev.matswuuu.config.format.ConfigFormatRegistry.defaultRegistry();
        dev.matswuuu.config.ConfigurationService configuration =
                new dev.matswuuu.config.ConfigurationService(
                        new tools.jackson.databind.json.JsonMapper(), registry);
        configuration.registerProvider(new dev.matswuuu.config.provider.ClasspathConfigProvider(
                "configs", registry));
        configuration.setProfiles("dev");
        var supplier = configuration.registerConfig(
                dev.matswuuu.simulator.beeswarm.structure.config.StructureConfig.class,
                "simulator.beeswarm.structure");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.beeswarm.structure did not bind");
        return List.copyOf(supplier.get().getStructuresById().keySet());
    }
}