package dev.matswuuu.simulator.beeswarm.entity.mob;

import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.simulator.beeswarm.perk.BssPerk;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.world.SimulatorWorld;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Where a mob is, and how long it stays dead. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.entity.mob.EnemyMobService}, which had exactly two methods and one
 * of them was a transport.
 *
 * <h2>THE FINDING OF THIS SLICE: there is no source of mobs on this platform</h2>
 *
 * <p>Not "the spawn task is not ported yet" — there is nothing to spawn <em>from</em>. The
 * monolith's chain is four links and this repository can answer two of them:
 *
 * <ol>
 *   <li>{@code EnemyMobConfiguration} read {@code mob.enemy} and deserialized nine mobs onto each
 *       player's {@code User.mobs}. <b>Ported</b> — {@link dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMobConfiguration}
 *       and {@code configs/mob.yml}.</li>
 *   <li>{@code AreaMobSpawnTask} ran at 1 Hz over every online player's {@code mobs}, and for each
 *       mob asked whether the player was standing inside {@code mob.getSpawnArea()} and whether
 *       {@code deathTime < now - respawnCooldown}. <b>The area does not resolve.</b> The monolith's
 *       {@code BoundingBoxDeserializer} resolved a {@code spawnArea} name to a
 *       {@code FieldService} field if one existed and otherwise to a Wada world-object box.
 *       {@code configs/field.yml}'s own header says the second of those "does not exist on this
 *       platform", and it still does: all sixteen of the monolith's fields are declared, but their
 *       geometry is a placeholder cylinder — one radius-8 flower layer at y 64 — because the shape
 *       came from that registry. So six of the nine mobs
 *       ({@code spider}, {@code ladybug}, {@code mantis}, {@code rhino_beetle}, {@code scorpion},
 *       {@code werewolf}) name a field whose <em>rectangle is not the right shape</em>, which is no
 *       more usable than naming a field that was not ported, and three ({@code cavebear},
 *       {@code kingbeetle}, {@code stumpsnail}) name a box that nothing here reads.</li>
 *   <li>{@code EnemyMobService.getSpawnLocation} read the map point {@code enemy-mob/<name>}.
 *       <b>Ported, as {@link #getSpawnLocation}.</b> Whether the map declares those points is a
 *       property of the map, which lives on the map service and not in this repository — the same
 *       position {@link dev.matswuuu.simulator.beeswarm.hive.HiveZone} is in about
 *       {@code hiveconvert}.</li>
 *   <li>{@code AreaMobManager} built the NMS entity, targeted the player and added the mob to
 *       {@code User.targetMobs}. <b>The entity is the mob-entity wave</b> (see {@link AbstractMob}),
 *       and {@code targetMobs} — the map {@code BeeAttackHandler} reads — is a transient list that
 *       only step four ever populates.</li>
 * </ol>
 *
 * <p>So a bee on this platform has nothing to target, and
 * {@link dev.matswuuu.simulator.beeswarm.bee.handler.BeeAttackHandler} is registered by nobody for
 * the same reason {@code BeeAbilityHandler}'s server half is: a handler that can never claim a bee
 * is a component with no reader. That reasoning is recorded in
 * {@code BssEnemyMobWiringTest.theCompositionRootRegistersNoAttackHandler}.
 *
 * <h2>The point group, and why the <em>stored</em> name is the key</h2>
 *
 * <p>The monolith's {@code getUniquePointLocation(new String[]{"enemy-mob", mob.getOriginalName()})}
 * is a two-segment path, and six of the nine mob names carry a trailing {@code %1} — so the map
 * point is literally named {@code spider%1}. {@link EnemyMob#getOriginalName()} is the suffixed
 * string for exactly this reason; {@link EnemyMob#getName()} would look up {@code spider} and find
 * nothing.
 *
 * <p><b>The platform has no group-scoped point lookup, and that is worth stating.</b> Verified in
 * the resolved {@code dev.matswuuu.world:world:1.0.0-SNAPSHOT} jar:
 * {@code BaseWorld.getPoints(String)} is {@code points.get(name)} — a group — while
 * {@code findPoints(String group, String name)}, which {@code getPoint(group, name)} delegates to,
 * walks <em>every</em> group and keeps the points whose name matches, ignoring its first argument.
 * So the two-argument {@code getPoint} is a global name lookup and cannot express "the
 * {@code enemy-mob} point called {@code spider%1}". This class therefore reads the group itself
 * and filters by name, which is both narrower and what the monolith meant.
 *
 * <h2>An absent point is a warning, and the mob is simply absent</h2>
 *
 * <p>Same rule and same reason as {@code HiveZone} and
 * {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots}: this runs in
 * {@code registerBeans()}, before {@code postInit()} has started the bee tick, so a map that
 * declares none of the nine would take the plugin down over a map annotation. Worlds are visited in
 * id order, first match wins, one warning names the scanned world ids, and
 * {@link #getSpawnLocation(EnemyMob)} answers {@code null} for a mob nobody declared a point for.
 *
 * <h2>What is not here: {@code updateMobInfo}</h2>
 *
 * <p>The monolith's other method pushed {@code MOB_INFO_UPDATE} — the frozen
 * {@link dev.matswuuu.simulator.beeswarm.BssChannel#MOB_INFO_UPDATE}, which this repository already
 * declares — with the mob id, the world name, the respawn deadline and the spawn point's vector. It
 * needs a <em>spawned</em> mob and a Bukkit player, and its only caller in the monolith was the
 * mob-defeat listener, which fires on a kill this platform cannot produce. So it is not ported:
 * a transport with no sender is the shape {@code ServerBeeGatherHandler}'s javadoc already declines
 * for {@code PlayerCollectPollenEvent}. The arithmetic it wrapped is
 * {@link #respawnDeadline(EnemyMob)} and that <em>is</em> here, because it is a function of the mob
 * and the player rather than of a connection.
 */
@Slf4j
public class EnemyMobService {

    /** The map point group the mobs' spawn points live under. The monolith's literal. */
    public static final String POINT_GROUP = "enemy-mob";

    /**
     * {@code GamePlayerUtil.getRespawnCooldown}'s perk bonus: {@code respawnTime += 0.15F}.
     *
     * <p>A fraction of the cooldown removed, not a multiplier on it, so it composes with the
     * {@code MOB_RESPAWN_TIME} stat rather than replacing it — {@code (1 - t)} with
     * {@code t = stat + perk}.
     */
    public static final double FAST_RESPAWN_BONUS = 0.15D;

    private final Map<String, SpawnPoint> spawnPoints;

    /**
     * Production: resolve every {@code enemy-mob} point once, at construction, across all worlds.
     *
     * <p>Reads the point's raw location rather than {@code getAdjustedLocation()}, because the
     * platform's adjusted form parses the point's tag as up to five whitespace-separated offsets
     * and <b>throws</b> {@code MalformedTagException} on a non-numeric one. A map annotation must
     * not be able to take boot down — the argument {@code HiveZone} and
     * {@code WorldHiveSlots} already make.
     */
    public EnemyMobService(SimulatorWorldService worldService) {
        this(read(worldService));
    }

    /**
     * Test seam, and the shape the production constructor reduces to.
     *
     * <p>{@code BaseWorld} and {@code WorldPoint} both need
     * {@code ru.cristalix.core:bukkit-api}, which this module's test classpath must not carry —
     * a Mockito mock of {@code dev.matswuuu.world.BaseWorld} fails with
     * {@code NoClassDefFoundError: ru/cristalix/core/build/BuildWorldState}. Same split, and same
     * reason, as {@code HiveZone(Resolved)} and {@code WorldHiveSlots(List<V3>)}.
     */
    public EnemyMobService(Map<String, SpawnPoint> spawnPoints) {
        this.spawnPoints = Collections.unmodifiableMap(new LinkedHashMap<>(spawnPoints));
    }

    private static Map<String, SpawnPoint> read(SimulatorWorldService worldService) {
        Map<String, SpawnPoint> points = new LinkedHashMap<>();
        for (SimulatorWorld world : worldService.getWorlds().stream()
                .sorted(Comparator.comparing(SimulatorWorld::getId)).toList()) {
            world.getMap().getPoints(POINT_GROUP).forEach(point -> {
                if (points.containsKey(point.getName())) {
                    // First world in id order wins, as HiveZone does for hiveconvert. A duplicated
                    // annotation is a map problem and the log line is where it gets reported.
                    log.warn("Point group '{}' declares '{}' in more than one world; {} wins",
                            POINT_GROUP, point.getName(), points.get(point.getName()).worldId());
                    return;
                }
                var location = point.getLocation();
                points.put(point.getName(),
                        new SpawnPoint(world.getId(), new V3(location.getX(), location.getY(),
                                location.getZ())));
            });
        }

        if (points.isEmpty()) {
            log.warn("No world declares an '{}' point, so no mob has a spawn location and none can "
                            + "ever appear. Scanned worlds: {}", POINT_GROUP,
                    worldService.getWorlds().stream().map(SimulatorWorld::getId).sorted().toList());
        }
        return points;
    }

    /**
     * Where this mob spawns, or {@code null} when the map declares no point for it.
     *
     * @param mob the mob, looked up by {@link EnemyMob#getOriginalName()} — see the class comment
     */
    public V3 getSpawnLocation(EnemyMob mob) {
        SpawnPoint point = this.spawnPoints.get(mob.getOriginalName());
        return point == null ? null : point.position().copy();
    }

    /** The world {@link #getSpawnLocation} answered from, or {@code null}. */
    public String getSpawnWorldId(EnemyMob mob) {
        SpawnPoint point = this.spawnPoints.get(mob.getOriginalName());
        return point == null ? null : point.worldId();
    }

    /** Every mob name the map declared a point for, in scan order. */
    public Set<String> declaredSpawnPoints() {
        return Collections.unmodifiableSet(this.spawnPoints.keySet());
    }

    /**
     * How long this player waits before the mob respawns for them, in milliseconds.
     *
     * <p>The monolith's {@code GamePlayerUtil.getRespawnCooldown}, verbatim:
     * <pre>{@code
     *   var respawnTime = gamePlayer.getStatMap().getValue(StatName.MOB_RESPAWN_TIME);
     *   if (gamePlayer.getSubscriptions().containsKey("fast-mob-respawn-perk")) respawnTime += 0.15F;
     *   return (long) (mob.getRespawnCooldown() * (1 - respawnTime));
     * }</pre>
     *
     * <p>Three things are load-bearing in those four lines.
     *
     * <ul>
     *   <li><b>{@code MOB_RESPAWN_TIME} is read bare, not as {@code 1 + value}.</b> It is a
     *       <em>fraction of the cooldown removed</em>, so its default {@code 0.0} means "the full
     *       cooldown" — the same bare-read rule {@link BeeStatNames#CAPACITY_MULTIPLIER} and
     *       {@link BeeStatNames#CONVERT_RATE} follow. Its declared type is {@code flat}, not
     *       {@code percent}: the migration tool's {@code STAT_TYPE_OVERRIDES} retypes it from the
     *       monolith's {@code percentage} and says why ("0 seconds, 1 treat — amounts, not
     *       fractions"), so the platform's "apply {@code 1 + value} yourself" rule does not govern
     *       it at all.</li>
     *   <li><b>The result is not clamped at zero.</b> A {@code MOB_RESPAWN_TIME} above 1 — and
     *       {@code configs/stat-monolith.yml} caps it at {@code maxValue: 1000.0} — makes the
     *       product negative and the cast produces a negative cooldown, which every comparison
     *       against it answers as "respawn long ago". That is the monolith's arithmetic and this is
     *       a balance decision, not a defect to repair here.</li>
     *   <li><b>The perk is a constant, not a stat.</b> The platform's {@code PerkDefinition} has no
     *       stat at all, so a perk cannot shorten a respawn by granting one; the bonus is chosen in
     *       Java at the call site, exactly as {@link BssPerk#DOUBLE_POLLEN_MULTIPLIER} is chosen in
     *       {@link dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler}.</li>
     * </ul>
     *
     * <p><b>One sub-millisecond divergence from the monolith, stated so nobody re-derives
     * "fixed" it.</b> The monolith's {@code StatMap.getValue} returned a {@code double}; here
     * {@code getStatValue} answers a {@link dev.matswuuu.simulator.number.BigNumber} and the
     * arithmetic runs on its {@code toDouble()}, which is a decimal round trip — so
     * {@code new BigNumber(0.3).toDouble()} is {@code 0.30000000000000004}, one ULP above the double
     * literal. Adding {@link #FAST_RESPAWN_BONUS} gives {@code 0.45000000000000007} where pure
     * double arithmetic gives {@code 0.44999999999999996}, and those straddle the truncation: a
     * stat of 0.3 with the perk is 23759999 ms here against 23760000 ms in the monolith. On a
     * twelve-hour cooldown that is nothing, and clamping or rounding to hide it would be a second
     * divergence. {@code EnemyMobServiceTest.theFastRespawnPerkAddsFifteenHundredthsOnTopOfTheStat}
     * pins both the agreeing case ({@code 0.25}) and the differing one.
     *
     * @param player the mob's owner; {@code null} is not possible on the only call path there is
     *               today, and would throw a {@link NullPointerException} rather than quietly
     *               answer the uncooldowned number
     */
    public long respawnCooldown(BeeSwarmPlayer player, EnemyMob mob) {
        double respawnTime = player.getStatValue(BeeStatNames.MOB_RESPAWN_TIME).toDouble();
        if (player.hasPerk(BssPerk.FAST_MOB_RESPAWN)) {
            respawnTime += FAST_RESPAWN_BONUS;
        }
        return (long) (mob.getRespawnCooldown() * (1 - respawnTime));
    }

    /**
     * The epoch millis at which this mob becomes available to this player again: {@code deathTime +
     * } {@link #respawnCooldown}.
     *
     * <p>This is the value the monolith's {@code updateMobInfo} put on the wire, and it is here
     * rather than there because it is arithmetic on two of this class's own arguments. The
     * {@code 0} of a mob that has never died is the monolith's own ambiguity: {@code deathTime + 0}
     * is the epoch, which every {@code deathTime < now - cooldown} comparison answers as "due
     * now", so a never-died mob is due immediately — which is what the spawn task wants, because it
     * only asks about a mob that is {@code !alive}.
     */
    public long respawnDeadline(EnemyMob mob, BeeSwarmPlayer player) {
        return mob.getDeathTime() + respawnCooldown(player, mob);
    }

    /**
     * A resolved spawn point: the world's id and the position, kept together so the two cannot
     * disagree.
     *
     * <p>A record holding a {@link V3} has value equality that is identity-based on the vector —
     * {@code V3} deliberately has no {@code equals}/{@code hashCode} — so this is keyed on the
     * world's id alone in every lookup, which is why it needs both halves.
     */
    public record SpawnPoint(String worldId, V3 position) {
    }

}
