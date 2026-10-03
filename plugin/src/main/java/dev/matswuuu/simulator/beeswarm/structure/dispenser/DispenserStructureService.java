package dev.matswuuu.simulator.beeswarm.structure.dispenser;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.reward.config.GameObjectReward;
import dev.matswuuu.simulator.reward.config.Reward;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The monolith's {@code dev.matswuuu.beeswarm.structure.dispenser.UserPressDispenserListener},
 * whole — because the whole thing was two statements:
 *
 * <pre>{@code
 *     var gamePlayer = event.getGamePlayer();
 *     var structure = event.getStructure();
 *     rewardService.reward(gamePlayer, I18N.BEESWARM_STRUCTURE_DISPENSER_GOT_ITEMS, null, structure.getRewards());
 * }</pre>
 *
 * <h2>What is left to refuse, and it is no longer the shipped table</h2>
 *
 * <p>Task 37 refused the {@link StructureType#DISPENSER} rule by name with the words <em>"the reward
 * system … {@code dev.matswuuu.beeswarm.reward.RewardService} does not exist here"</em>. The first
 * clause was wrong and this file is why: the reward system <b>is</b> here, it is
 * {@link RewardService}, it is built by {@code SimulatorModule.preInit()} as
 * {@code new RewardService()} and handed the platform's own
 * {@code StatRewardHandler} and {@code GameObjectRewardHandler(gameObjectService, playerService)},
 * and {@code SimulatorPlayer implements RewardTarget}. So the monolith's call has a destination:
 *
 * <pre>{@code
 *     rewardService.reward(dispenser.toRewards(), player);
 * }</pre>
 *
 * <p>which is the same statement with the argument order the platform uses and a
 * {@code List<GameObjectReward>} in place of the monolith's {@code Collection<Reward>}.
 * {@link GameObjectRewardHandler}'s body — {@code create(name)}, {@code setQuantity} if
 * {@code CountableItem}, {@code playerService.addItem} — is the monolith's
 * {@code ItemRewardHandler} line for line, so <b>this rule registers no handler and adds no payout
 * path</b>; it hands the platform's own handler a row.
 *
 * <p><b>Both of that refusal's causes are now gone.</b> The second was the shipped table's
 * {@code ant-pass}, a {@code dev.matswuuu.beeswarm.data.item.inventory} entry in the monolith and no
 * game object in this build — {@link #missingItem(DispenserStructure)} refused the whole table for
 * exactly that, and it did so correctly. {@code simulator.beeswarm.item.base.other} now declares the
 * name as {@link dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem}, so a press of the shipped
 * {@code ant-pass-dispenser} pays. What is still refused is a table naming anything else — and the
 * monolith's {@code ant-pass} is on {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService}
 * now, so the pass this NPC hands out is worth something.
 *
 * <h2>Every name is resolved before anything is handed out</h2>
 *
 * <p>{@code GameObjectRewardHandler} calls {@code gameObjectService.create(name)}, and
 * {@code create(String)} delegates to {@code requireDefinition(String)}, which <b>throws</b> for an
 * unknown name. That throw would land inside a Bukkit right-click handler on a player's first press,
 * with the cooldown already charged and a stack trace instead of a refusal — the exact failure shape
 * {@link StructureService.Outcome#RULE_NOT_PORTED} exists to avoid. So every name is looked up with
 * the non-throwing {@code getDefinition} first.
 *
 * <p><b>A table with one unknown name pays nothing at all, rather than paying the rest.</b> That is a
 * decision and not a forced one: {@code ant-pass: 1} and {@code royal-jelly: 2} in one table could
 * be paid as {@code royal-jelly: 2}. It is refused whole because a partial payout is invisible — the
 * player is told nothing either way, because {@code AGENTS.md} says user-facing strings are
 * hardcoded literals and this project has no i18n layer — so a press that quietly skipped a declared
 * item would read as a press that worked. The log names every missing name, and the cooldown is
 * charged regardless, which is {@link StructureService#press}'s rule and the monolith's.
 *
 * <p><b>It is not hypothetical and the name is no longer {@code ant-pass}.</b> {@code stinger} — which
 * three of the five shipped ant-challenge reward bands carry, and which {@code BssShopTest} still lists
 * {@code NOT_REGISTERED} — is a monolith {@code item.craftable.usable.boost} {@code StatBoosterItem}
 * with a duration and a {@code BEE_ATTACK} percentage buff, on a different file and a prefix this
 * repository does not have. It is the standing example of what {@link #missingItem(DispenserStructure)}
 * exists for.
 *
 * <h2>Not one of the composition root's handed-out services</h2>
 *
 * <p>Its only reader is the one line in {@code BeeSwarmSimulatorModule.registerBeans()} that hands
 * it to {@link StructureService#register}, the same shape as
 * {@link dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructureService}.
 *
 * <p><b>Threading: main thread.</b> It reads a game-object definition map, creates a {@code GameObject}
 * and writes a player's inventory. The sole production caller is
 * {@link dev.matswuuu.simulator.beeswarm.structure.StructureNpcPlacer}'s NPC right-click callback,
 * which is a Bukkit packet handler. Never from the injected {@code executor}.
 */
@Slf4j
public class DispenserStructureService implements StructureService.StructureRule {

    /**
     * The platform's reward service — <b>not</b> this repository's, and constructed by
     * {@code SimulatorModule.preInit()}. It is a {@code protected} field of the base module, so the
     * composition root reads it by bare name and passes it here; this class never builds one.
     */
    private final RewardService rewardService;

    /**
     * Only for {@link #missingItem(DispenserStructure)}, which asks {@code getDefinition} rather than
     * {@code create}. Taking the service for a validation and nothing else is worth the argument,
     * because the alternative — calling {@code create} and catching — would roll a modifier's stats
     * on the way to discovering the name was unknown.
     */
    private final GameObjectService gameObjectService;

    public DispenserStructureService(RewardService rewardService, GameObjectService gameObjectService) {
        this.rewardService = Objects.requireNonNull(rewardService, "rewardService");
        this.gameObjectService = Objects.requireNonNull(gameObjectService, "gameObjectService");
    }

    /**
     * Hands out every item the structure's table names.
     *
     * @return {@link StructureService.Outcome#ACTIVATED} when the table was handed to
     *         {@link RewardService}, {@link StructureService.Outcome#NO_REWARD} when it was empty or
     *         named something this build has no game object for
     */
    @Override
    public StructureService.Outcome apply(BeeSwarmPlayer player, Structure structure) {
        if (!(structure instanceof DispenserStructure dispenser)) {
            // Unreachable from StructureService, which dispatches on getType(); stated for the same
            // reason BoosterStructureService states it — a cast that throws from inside a
            // right-click handler is the failure this slice exists to not have.
            log.warn("A {} structure reached the dispenser rule.", structure.getType());
            return StructureService.Outcome.RULE_NOT_PORTED;
        }

        if (dispenser.getItems().isEmpty()) {
            log.warn("Player {} pressed {}, whose item table is empty, so there was nothing to hand "
                            + "out. The shipped table is configs/structure.yml's `items:`; this means "
                            + "the entry declared none, which StructureDefinition permits only when "
                            + "the map is present and empty.",
                    player.getId(), structure);
            return StructureService.Outcome.NO_REWARD;
        }

        List<String> missing = missingItem(dispenser);
        if (!missing.isEmpty()) {
            log.error("Player {} pressed {}, which hands out {}, and {} of those name no game "
                            + "object this build has: {}. Nothing was handed out. Every `items:` name "
                            + "on a DISPENSER must be a GameObjectService definition name. The shipped "
                            + "table's ant-pass is one since simulator.beeswarm.item.base.other "
                            + "declared it; `stinger` is not, because the monolith's "
                            + "`item.craftable.usable.boost` StatBoosterItem family is a different "
                            + "prefix and is not ported.",
                    player.getId(), structure, dispenser.getItems().keySet(), missing.size(),
                    missing);
            return StructureService.Outcome.NO_REWARD;
        }

        // `List.copyOf` rather than a cast, and the reason is Java's invariance: the platform's
        // signature is `reward(Collection<Reward>, RewardTarget)` and a `List<GameObjectReward>` is
        // not a `Collection<Reward>`. One immutable copy per press, taken here rather than by
        // widening toRewards()'s own return type - the precise type is what a test reads, and the
        // platform's `GameObjectRewardHandler.reward(C, GameObjectReward)` bridge casts it back on
        // the way in, which it can only do because the runtime element is a GameObjectReward.
        List<Reward> rows = List.copyOf(dispenser.toRewards());
        this.rewardService.reward(rows, player);
        log.debug("Player {} pressed {}: handed {} reward(s) to RewardService - {}.",
                player.getId(), structure, rows.size(), dispenser.getItems());
        return StructureService.Outcome.ACTIVATED;
    }

    /**
     * The names in {@code dispenser}'s table that {@code GameObjectService} has no definition for.
     *
     * <p>{@code getDefinition} rather than {@code create}: {@code create(String)} is
     * {@code requireDefinition(name)} followed by a factory call, and the factory call for a
     * {@code stat-modifier} <b>rolls the modifier's stats</b>. Validating by creating would spend a
     * roll on the way to finding out the name was unknown.
     *
     * <p>Empty when every name resolves, which is the shipped state for every table except the one
     * this project ships.
     */
    private List<String> missingItem(DispenserStructure dispenser) {
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, Long> entry : dispenser.getItems().entrySet()) {
            if (this.gameObjectService.getDefinition(entry.getKey()).isEmpty()) {
                missing.add(entry.getKey());
            }
        }
        return List.copyOf(missing);
    }
}