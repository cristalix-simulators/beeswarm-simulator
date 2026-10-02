package dev.matswuuu.simulator.beeswarm.bee.handler;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.BeeHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee;
import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.UUID;

/**
 * One step of the bee AI for a bee that is flying out to produce an ability. The monolith's
 * {@code dev.matswuuu.beeswarm.controller.bee.handler.BeeAbilityHandler}, verbatim — and
 * <b>nothing constructs it</b>.
 *
 * <h2>Why it exists at all, when no subclass is registered</h2>
 *
 * <p>Task 7 deferred {@code ServerBeeAbilityHandler} and this is the half of it that is
 * independent of the thing that is still missing. The class is twenty lines and it is the whole of
 * the chain contract for abilities: {@link #getPriority()}, the
 * {@link #handle(UUID, int, EntityBee)} shape, and the two hooks a subclass has to supply. It is
 * here so that the one number Wave 3 will have to agree with — {@code Integer.MAX_VALUE - 2} — is
 * pinned by a test <em>now</em>, against the handler it has to tie with, rather than discovered as
 * a silently reordered AI later.
 *
 * <p>It is in {@code bee.handler} beside {@link ServerBeeGatherHandler} rather than in
 * {@code bee.controller.handler} beside {@link
   dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler},
 * because {@code bee/controller/} is frozen for this wave. That leaves the two concrete bee
 * handlers in the same package and the two abstract ones in different ones, which is the split
 * {@link ServerBeeGatherHandler}'s "DOC DRIFT" paragraph already records for the gather pair.
 *
 * <h2>The priority ties with {@code BeeHiveHandler}, and stability decides it</h2>
 *
 * <p>Both are {@code Integer.MAX_VALUE - 2}. {@link BeeEntityController#registerHandler} sorts
 * ascending with {@code List.sort}, which is <b>stable</b>, so the tie resolves by registration
 * order — and the composition root registers the hive first, because
 * {@link dev.matswuuu.simulator.beeswarm.hive.PollenConversionService} reads the chain back through
 * {@code getHandler(BeeHiveHandler.class)} and a handler built later would answer {@code null} on a
 * path that is in fact wired. So <b>Hive always wins</b>, which is the monolith's order too:
 * {@code ServerBeeHiveHandler} is constructed by Spring before {@code ServerBeeAbilityHandler}
 * because both take {@code AbilityService} and {@code FieldService} and neither depends on the
 * other, so field order decided it there as well.
 *
 * <p>{@code HandlerPriorityTest} pins both directions of the tie, because a stable sort is only a
 * guarantee about <em>equal</em> keys and a future edit that moved a {@code new} line would change
 * the AI with no compiler help and no failing assertion.
 *
 * <h2>The two hooks, and what is behind them</h2>
 *
 * <p>{@link #getToken} returns where the bee should fly, or {@code null} to decline;
 * {@link #spawnToken} is called on arrival. In the monolith the thing those two name is a
 * {@code dev.matswuuu.beeswarm.entity.token.AbstractToken}, and the arrival path runs
 * {@code TokenService.tick} → an {@code AxisAlignedBB} intersection against every online player →
 * {@code UserCollectTokenEvent} → one of eighteen listeners that apply the effect.
 *
 * <p><b>That arrival path is now ported</b> — see
 * {@link dev.matswuuu.simulator.beeswarm.token.TokenService}, which owns a token's whole lifecycle
 * and collects one by intersection — and the handler is still not written. The blocker is not the
 * token any more; it is the four of {@link #getToken}'s seven steps that have no input here. Its
 * own javadoc enumerates them.
 *
 * <p>So the honest position is that <b>this class is the chain contract and not a behaviour</b>.
 * Nothing flies a bee to an ability token today, which is also why registering a subclass would be
 * worse than not having one: a bee that left the swarm for a point in the field and arrived at a
 * token nobody collects would have cost a player their swarm formation and their pollen trip, once
 * every 10–45 seconds, and paid nothing for it. {@code HandlerPriorityTest} therefore proves the
 * chain's behaviour with a test subclass, and production registers neither.
 */
public abstract class BeeAbilityHandler implements BeeHandler {

    /**
     * Verbatim from the monolith, and equal to
     * {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler#getPriority()}.
     * See {@link BeeHandler} for why the chain sorts ascending and why that puts the hive first.
     */
    public static final int PRIORITY = Integer.MAX_VALUE - 2;

    /**
     * Self-registering, for the reason both sibling abstract handlers are: nothing in
     * {@code BeeEntityController} constructs handlers, so a handler that forgot would be silently
     * absent rather than loudly missing.
     */
    protected BeeAbilityHandler(BeeEntityController beeEntityController) {
        beeEntityController.registerHandler(this);
    }

    /**
     * Where this bee should fly to produce its ability, or {@code null} to decline and let the rest
     * of the chain try.
     *
     * <p>The monolith's implementation did, in order: read the per-bee token state; return the
     * stored target if it had one; return {@code null} while the 10–45 second cooldown had not
     * passed; resolve the player and its Bukkit {@code Player}; derive an
     * {@link dev.matswuuu.simulator.beeswarm.ability.AbilityType} from the player's current field
     * and target mobs; rescan the blocks around the player (500 ms while moving, 1500 ms standing)
     * for flower blocks or passable ones; pick one at random; draw an ability for the bee's
     * {@link dev.matswuuu.simulator.beeswarm.ability.AbilityService}; and hand back the position.
     *
     * <p>Three of those are ready and four are not. The scan, the cooldown and
     * {@link dev.matswuuu.simulator.beeswarm.ability.AbilityService#select} exist; the
     * {@code AbilityType} derivation does not ({@code User.getTargetMobs()} is a mob system and
     * "which field is the player standing in" is not a notion this port has), the passability
     * ray-trace needs the NMS {@code World} the monolith wrapped, and {@code beeType.yml} — which
     * is where a bee's ability slots come from — is not ported. So the whole method is abstract.
     */
    protected abstract V3 getToken(UUID playerId, int beeIndex);

    /**
     * Called from {@link #handle} once the bee has arrived, to put the ability into the world.
     *
     * <p>The monolith's set {@code tokenSpawned}, stamped {@code spawnTime} and handed the token to
     * {@code TokenService.spawnToken}. {@code AbstractToken.spawnTime}'s default is
     * {@code TimeUtil.millis()}, so {@code isExpired()} is false from the moment of construction —
     * stamping it again was a reset of a clock that had not started, which matters only because the
     * token was reused across the flight.
     */
    protected abstract void spawnToken(UUID playerId, int beeIndex);

    @Override
    public int getPriority() {
        return PRIORITY;
    }

    /**
     * Fly the bee to its ability target, and produce the ability when it gets there.
     *
     * <p>{@code squaredDistance < 0.01} rather than the {@code <= 0.01} the two siblings use: that
     * is the monolith's comparison here and this is not a change to make quietly, because the two
     * differ by nothing observable and the discrepancy is worth a reader knowing about rather than
     * worth a fix that would look like one.
     *
     * <p>{@link #spawnToken} runs and the handler <b>still returns the token position</b> — so the
     * bee claims this tick and the chain's remaining handlers are not consulted. The monolith did
     * the same, which is what makes "one bee produces one ability per arrival" true without an
     * extra state flag.
     */
    @Override
    public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
        V3 token = getToken(playerId, beeIndex);
        if (token == null) {
            return null;
        }

        if (token.squaredDistance(bee.getPosition()) < 0.01) {
            spawnToken(playerId, beeIndex);
        }

        return token;
    }
}