package dev.matswuuu.simulator.beeswarm.structure.dispenser;

import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureType;
import dev.matswuuu.simulator.beeswarm.structure.config.StructureDefinition;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.reward.config.GameObjectReward;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The monolith's {@code dev.matswuuu.beeswarm.structure.dispenser.Dispenser}: the second of the two
 * structures that carry state, and the second {@link Structure} subclass in this package tree for
 * exactly {@link dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructure}'s reason.
 *
 * <p>Its state is the {@code Map<String, Long> items} the monolith's constructor took and its
 * {@code getRewards()} turned into a {@code Collection<Reward>} — one {@code RewardType.ITEM} row per
 * entry, {@code min == max == the amount}, {@code probability == 1}. That map is verbatim from
 * {@code configs/beeswarm/structure/dispenser.yml} at {@code e08774ee}, which declared exactly one
 * entry, {@code ant-pass: 1}.
 *
 * <h2>Why this is a subclass and not a field on {@link Structure}</h2>
 *
 * <p>Its class comment says the other kinds carry no per-kind state and is now half true: the
 * booster carries a colour and the dispenser an item table, and the other four are plain instances.
 * Putting {@code items} on the base class would give nine structures a {@code null} map and a
 * documentation obligation, which is the "a field nothing reads" shape the composition root exists
 * to prevent, applied one level down.
 *
 * <h2>{@link #toRewards()} produces the platform's {@link GameObjectReward}, not the monolith's</h2>
 *
 * <p>The monolith's {@code Reward} no longer exists on this platform. Its live successor is
 * {@code dev.matswuuu.simulator.reward.config.GameObjectReward} — {@code {name, quantity}} — and
 * {@code RewardService} dispatches it to
 * {@code dev.matswuuu.simulator.reward.handler.player.GameObjectRewardHandler}, whose body is
 * {@code create(name)}, {@code setQuantity(quantity)} if it is a {@code CountableItem}, and
 * {@code playerService.addItem}. That is byte-for-byte what the monolith's
 * {@code ItemRewardHandler} did with a {@code RewardType.ITEM} row, which is why this rule needed no
 * handler of its own.
 *
 * <p><b>The {@code id} is set as well as the name, and nothing on this path reads it.</b>
 * {@code Reward.getId()} has exactly two readers in the resolved jar — {@code PlayerBattlePassStore}
 * and {@code BattlePassRewardEventListener}, both of them tracking which one-time battlepass rewards
 * a player has already claimed. {@code RewardService.reward} never touches it. It is set because the
 * item name <em>is</em> this reward's identity (the dispenser's map is keyed by name, so there is
 * exactly one row per name) and a {@code null} there would be a latent trap for the wave that routes
 * a dispenser reward through that tracking.
 */
public class DispenserStructure extends Structure {

    /**
     * The item table, keyed by game-object definition name.
     *
     * <p>A {@link LinkedHashMap} copy in an unmodifiable wrapper, and not the config's own map: the
     * monolith read a {@code Map} Jackson had just built, {@code toRewards()} iterated it on every
     * press, and {@code /sim reload} rebinds {@code simulator.beeswarm.structure} into a fresh
     * instance — so a captured map would either be frozen at boot or be mutated under a press.
     * Copying at construction means the press reads the same map the NPC was placed from.
     *
     * <p>Never {@code null} and possibly empty: {@link StructureDefinition} refuses a {@code DISPENSER}
     * that states no {@code items}, so the empty case is reachable only from a hand-built structure
     * in a test, and {@link DispenserStructureService} treats it as a refusal rather than a no-op.
     */
    private final Map<String, Long> items;

    /**
     * @param type            must be {@link StructureType#DISPENSER}; see {@link StructureDefinition}
     * @param id              the structure id, {@code ant-pass-dispenser}
     * @param point           the map point name, {@code ant-pass-disp}
     * @param cooldownMillis  the monolith's {@code cooldown: "pt2h"}, as {@code 7_200_000}
     * @param items           the item table, copied
     */
    public DispenserStructure(StructureType type, String id, String point, long cooldownMillis,
                              Map<String, Long> items) {
        super(type, id, point, cooldownMillis);
        this.items = Collections.unmodifiableMap(new LinkedHashMap<>(items));
    }

    /** The item table this dispenser hands out, in the order the config declared it. */
    public Map<String, Long> getItems() {
        return this.items;
    }

    /**
     * One {@link GameObjectReward} per entry — the monolith's {@code getRewards()}, whole.
     *
     * <p>{@code min == max == amount} and {@code probability == 1} in the monolith, which on this
     * platform is the {@code GameObjectReward}'s {@code quantity} and nothing else: the platform's
     * reward has no {@code min}/{@code max} pair and no probability, so the two fields the monolith
     * carried for a <em>range</em> are exactly the one it collapsed to.
     *
     * <p><b>No name is resolved here.</b> {@code GameObjectRewardHandler} calls
     * {@code gameObjectService.create(name)}, which throws
     * {@link IllegalArgumentException} for a name no definition declares — inside a Bukkit
     * right-click callback, on the first press, with no cooldown explanation. So the rule checks
     * every name against {@code GameObjectService.getDefinition} first and refuses the whole press if
     * any is unknown; see {@link DispenserStructureService}. This method stays pure config-to-object
     * translation, which is what makes it assertable without a game-object catalogue.
     *
     * <p><b>{@code BigNumber} rather than a {@code long}.</b> {@code GameObjectReward.quantity} is a
     * {@code BigNumber}, and {@link dev.matswuuu.simulator.number.BigNumber#BigNumber(double)} is the
     * constructor the platform's own {@code getQuantity} default uses. The amounts are small
     * integers in practice ({@code ant-pass: 1}), so no truncation question arises: there is no
     * {@code toInt()} anywhere on this path, which is deliberate — the known {@code BigNumber.add}
     * drift defect is upstream and this slice neither triggers it nor works around it.
     */
    public List<GameObjectReward> toRewards() {
        List<GameObjectReward> rewards = new ArrayList<>(this.items.size());
        for (Map.Entry<String, Long> entry : this.items.entrySet()) {
            GameObjectReward reward = new GameObjectReward();
            reward.setId(entry.getKey());
            reward.setName(entry.getKey());
            reward.setQuantity(new BigNumber(Objects.requireNonNull(entry.getValue(),
                    "items[" + entry.getKey() + "]")));
            rewards.add(reward);
        }
        return List.copyOf(rewards);
    }
}