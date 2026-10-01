package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.world.SimulatorWorld;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Where the hive's conversion zone is: the {@code hiveconvert} world point and the box around it.
 *
 * <p>Ported from the monolith's {@code gameWorldService.getUniquePointLocation("hiveconvert")} plus
 * the Wada {@code Zone} it fed — the same read {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots}
 * makes for {@code hiveslot}, one point instead of a list. The monolith reached it through Spring's
 * {@code @PostConstruct} on {@code HiveManager}; here it is a constructor argument, because there is
 * no Spring and because {@link HiveManager} is built in the composition root's {@code registerBeans()}.
 *
 * <h2>The box is the Wada zone's bounding box, and that is a decision rather than a convenience</h2>
 *
 * <p>The monolith built a Wada world object and let Wada's own collision pass detect entry:
 *
 * <pre>{@code
 * Zone.builder().size(4.75).height(3).color(new Color("#baa332"))
 *      .location(location.add(0.5, 0, 0.5))
 *      .onPlayerCollision((player, state, _) -> onCollisionStateChange(player, state == CollisionState.JOIN))
 *      .build();
 * }</pre>
 *
 * <p>Wada 4.18.1 is on the classpath and that call still compiles — verified in the resolved
 * {@code gg.cristalix:wada:4.18.1} jar, where {@code Zone$Builder} carries all five of
 * {@code size}/{@code height}/{@code color}/{@code location}/{@code onPlayerCollision}. It is
 * deliberately not used, and the reason is the collision side, not the API. Wada's
 * {@code AbstractWorldCollision.updateCollision()} detects entry by asking
 * {@code CraftWorld.getHandle().getEntities(entity, boundingBox, predicate)} for an NMS
 * {@code AxisAlignedBB} — a path into the client-mod loader's world-object manager, on a framework
 * whose zones are rendered and driven for connected clients. The platform already owns a
 * server-side equivalent: {@code dev.matswuuu.simulator.world.zone.ZoneIntersectionService}, built
 * and scheduled by {@code SimulatorModule.preInit()} and registered as a Bukkit {@code Listener} by
 * {@code SimulatorModule.registerEventListeners()}. That is what {@link HiveManager} extends, and
 * this class exists because it has to hand that listener a position.
 *
 * <p>So the geometry is reproduced here rather than delegated, and it is reproduced from the
 * resolved jar rather than from the builder's surface. Wada's {@code Zone.makeBoundingBox()} is
 * {@code javap -c}-confirmed to be:
 *
 * <pre>{@code
 * half = size / 2;
 * boundingBox = new AxisAlignedBB(x - half, y, z - half,  x + half, y + height, z + half);
 * }</pre>
 *
 * <p>which is why {@link #HALF_WIDTH} is {@code 4.75 / 2} and not {@code 4.75}: the monolith's
 * {@code size} is a <b>width</b>, and reading it as a half-extent would double the zone in both
 * axes. The {@code +0.5} on x and z is the block centre and is the monolith's literal.
 *
 * <h2>An absent point is empty, and empty is not a boot failure</h2>
 *
 * <p>The platform's own {@code SimulatorWorldService.requireLocation(String)} is a thin wrapper over
 * {@code BaseWorld.getPoint(...).orElseThrow()} — verified in the resolved
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar, where the static
 * {@code requireLocation(Iterable<BaseWorld>, String)} walks the worlds, keeps the first
 * {@code getPoint(name)} that is present, and throws {@code IllegalStateException("No location
 * found for %s")} when none is. The monolith used the {@code orElseThrow} shape and it was right
 * <em>there</em>: Spring's startup wiring failing took down a deployment that was already broken.
 *
 * <p>Here it would be a throw inside {@code registerBeans()}, before {@code postInit()} has started
 * the bee tick and before any player can log in, so a map without the point would take the whole
 * plugin down over a map annotation. The Wave 1 world config ships one world, {@code apiary}, and
 * whether its map declares the point is not something this repository can know — the map lives on
 * the map service. So this is the same shape {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots}
 * resolves {@code hiveslot} in, and the same reasoning: worlds visited in id order, first match
 * wins, an absent point logs one warning naming the scanned world ids, and nothing throws.
 *
 * <h2>First match wins rather than "exactly one", and that is also deliberate</h2>
 *
 * <p>The platform's {@code requireLocation} throws
 * {@code IllegalStateException("Duplicate point %s:%s and %s:%s")} on a second match. A duplicated
 * map annotation should not be a boot failure either, so a second world declaring {@code hiveconvert}
 * loses to the first in id order. The Wave 1 config ships one world, so the case is unreachable
 * today; the alternative — a warning — is the right shape for when it is not.
 *
 * <h2>The zone carries its world id, because coordinates alone are not a location</h2>
 *
 * <p>A {@code V3} is three doubles and no world, and the monolith's Wada zone was bound to a
 * {@code Location} and therefore to one world. Without this, a player standing at the same x/y/z in
 * a <em>different</em> simulator world would satisfy the box and start converting at a hive that is
 * not theirs. The id is compared against {@code SimulatorPlayer.getCurrentWorld()}, which is
 * platform state with no Bukkit call behind it.
 */
@Slf4j
public final class HiveZone {

    /** The point name the map declares the conversion zone under. The monolith's literal. */
    public static final String POINT_NAME = "hiveconvert";

    /**
     * Half the monolith's {@code Zone.builder().size(4.75)}.
     *
     * <p>Wada's {@code makeBoundingBox()} divides {@code size} by two and offsets the box by that,
     * so {@code size} is a <b>width</b>. Reproducing it as a half-extent would silently double the
     * zone on both horizontal axes. {@code javap -c} on the resolved {@code gg.cristalix:wada:4.18.1}
     * jar is the source of the claim; see the class comment for the disassembly.
     */
    public static final double HALF_WIDTH = 4.75 / 2;

    /** The monolith's {@code Zone.builder().height(3)}, and the box's vertical extent. */
    public static final double HEIGHT = 3;

    /**
     * The block centre offset the monolith applied to the point.
     *
     * <p>{@code location.add(0.5, 0, 0.5)} — the point names a block, and the box is centred on that
     * block rather than on its corner. Zero on y because Wada's box already starts at the location's
     * own y and grows <em>upward</em> by {@link #HEIGHT}.
     */
    public static final double CENTRE_OFFSET = 0.5;

    private final String worldId;
    private final V3 origin;

    /**
     * Production: reads the point from the world's map, once, at construction.
     *
     * <p>Every world is consulted, worlds in id order, so the answer does not depend on the
     * platform's iteration order — the same determinism argument
     * {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots} makes before its height sort.
     */
    public HiveZone(SimulatorWorldService worldService) {
        this(read(worldService));
    }

    /**
     * The already-resolved zone, or {@code null} when no world declares the point.
     *
     * <p>Test seam, and the shape the production constructor reduces to. The classes behind the real
     * read — {@code BaseWorld}, {@code WorldPoint} — need {@code ru.cristalix.core:bukkit-api},
     * which this module's test classpath must not carry; verified rather than assumed, since a
     * Mockito mock of {@code dev.matswuuu.world.BaseWorld} fails with
     * {@code NoClassDefFoundError: ru/cristalix/core/build/BuildWorldState}. Same split, and same
     * reason, as {@code WorldHiveSlots}'s {@code List<V3>} constructor.
     *
     * @param resolved the zone, or {@code null} for the map-declares-none case
     */
    public HiveZone(Resolved resolved) {
        this.worldId = resolved == null ? null : resolved.worldId();
        this.origin = resolved == null ? null : resolved.origin();
    }

    /** Test seam straight from a world id and a point, for a zone that is known to exist. */
    public HiveZone(String worldId, V3 point) {
        this.worldId = worldId;
        this.origin = point;
    }

    /**
     * The first world declaring {@code hiveconvert}, in id order, or {@code null}.
     *
     * <p>Reads the point's raw location, not its tag-adjusted one. The platform's
     * {@code requireLocation} applies {@code WorldPoint.getAdjustedLocation()}, which parses the
     * point's tag as up to five whitespace-separated offsets and <b>throws</b>
     * {@code MalformedTagException} on a non-numeric one. A map annotation must not be able to take
     * boot down, and {@code WorldHiveSlots} already reads {@code getLocation()} for the same reason
     * and states it.
     */
    private static Resolved read(SimulatorWorldService worldService) {
        for (SimulatorWorld world : worldService.getWorlds().stream()
                .sorted(Comparator.comparing(SimulatorWorld::getId)).toList()) {
            Optional<V3> point = world.getMap().getPoint(POINT_NAME)
                    .map(found -> found.getLocation())
                    .map(location -> new V3(location.getX(), location.getY(), location.getZ()));
            if (point.isPresent()) {
                return new Resolved(world.getId(), point.get());
            }
        }
        log.warn("No world declares a '{}' point, so the hive has no conversion zone and standing on "
                        + "it will do nothing. Scanned worlds: {}", POINT_NAME,
                worldService.getWorlds().stream().map(SimulatorWorld::getId).sorted().toList());
        return null;
    }

    /** Whether this zone resolved at all. The absent case is a no-op, never a throw. */
    public boolean isPresent() {
        return this.origin != null;
    }

    /** The world this zone's point is in, or {@code null} when the zone is absent. */
    public String worldId() {
        return this.worldId;
    }

    /**
     * Whether a player at {@code position} in {@code playerWorldId} is standing in the zone.
     *
     * <p>The world check is first and is not an optimisation: a {@link V3} carries no world, and
     * without it a player at the same coordinates in another simulator world would convert at a hive
     * that is not theirs.
     *
     * <p>Inclusive on every face, because Wada's {@code AxisAlignedBB} collision query is inclusive
     * and a player exactly on the boundary was inside the monolith's zone.
     */
    public boolean contains(String playerWorldId, V3 position) {
        if (this.origin == null || position == null || !this.worldId.equals(playerWorldId)) {
            return false;
        }
        double centreX = this.origin.getX() + CENTRE_OFFSET;
        double centreZ = this.origin.getZ() + CENTRE_OFFSET;
        double baseY = this.origin.getY();
        return Math.abs(position.getX() - centreX) <= HALF_WIDTH
                && Math.abs(position.getZ() - centreZ) <= HALF_WIDTH
                && position.getY() >= baseY
                && position.getY() <= baseY + HEIGHT;
    }

    /**
     * A resolved zone: the world's id and the point, kept together so the two cannot disagree.
     *
     * <p>A record holding a {@link V3} has value equality that is identity-based on the vector —
     * {@link V3} deliberately has no {@code equals}/{@code hashCode}. Nothing compares two zones, so
     * this costs nothing, but it is why the class exists rather than two loose fields.
     */
    public record Resolved(String worldId, V3 origin) {
    }

}
