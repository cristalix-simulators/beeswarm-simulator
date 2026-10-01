package dev.matswuuu.simulator.beeswarm.item.special;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * One {@code item.special} entry as its file declares it: a name, a kind, and a
 * {@code beansAmount} for the jelly beans.
 *
 * <p>A {@link GameObjectDefinition} rather than a {@link GameObject}, which is the platform's split
 * and the reason {@link BssSpecialItemFactory} exists at all.
 *
 * <h2>What the five monolith files actually held, and why this class is so thin</h2>
 *
 * <p>Four of the five are a name and nothing else:
 *
 * <pre>{@code
 * item.special.gumdrops.list:      - {type: gumdrops,      name: gumdrops}
 * item.special.magicBean.list:     - {type: magic-bean,    name: magic-bean}
 * item.special.microConverter.list:- {type: micro-converter,name: micro-converter}
 * item.special.nightBell.list:     - {type: night-bell,    name: night-bell}
 * }</pre>
 *
 * <p>and the fifth, {@code jellyBeans.yml}, holds {@code beansAmount: 6} with its entire
 * {@code beans} and {@code sharingBonusBean} blocks <b>commented out</b>. There is no
 * {@code buffs}, no {@code stats} and no stat reference anywhere in this family — see
 * {@link BssSpecialItem} on why the class is not {@code HasStats}, and
 * {@code BssSpecialItemDefinitionTest} for the mechanical claim that this definition holds no
 * {@code Stat} field, which is why {@code simulator.beeswarm.item.special} stays
 * <b>out</b> of {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES} (listing a prefix
 * that yields zero references is a failure, not an improvement — see
 * {@code BssShopTest.theShopGrantsNoStatAndSoIsNotAStatReferencingPrefix}).
 *
 * <h2>The per-kind tuning that the monolith kept in Java stays in Java</h2>
 *
 * <p>Three numbers are hard-coded in the monolith's listeners and are <b>not</b> here as config,
 * because putting them in YAML would be a claim the monolith's files do not support:
 *
 * <ul>
 *   <li>{@code GooService.gumdrop(event.getGamePlayer(), 10, 10)} — the gumdrop radius and amount.
 *       A literal in a listener, and {@code GumdropBarrage}'s own {@code radius}/{@code amount} are
 *       a <em>different</em> pair of numbers belonging to an ability. See
 *       {@link BssSpecialItemHandler}.</li>
 *   <li>{@code var beesRequired = 5} in {@code PlayerUseMagicBeanListener}, which carries the
 *       monolith's own {@code // todo: move to config}. Promoting a TODO to a config key is a
 *       decision the monolith author flagged but did not make.</li>
 *   <li>{@code timeService.setTime(12_250)} in {@code PlayerUseNightBellListener}.</li>
 * </ul>
 *
 * <p>{@code beansAmount} is the exception and it <b>is</b> config, because the monolith put it in
 * the file. It is a per-use count, not a stack count — see {@link #getBeansAmount()} for why those
 * are different numbers.
 */
@Data
public class BssSpecialItemDefinition implements GameObjectDefinition<BssSpecialItem> {

    @NotBlank
    private String name;

    /** Optional. Absent, a special item's display name falls back to {@link #getName()}. */
    private String displayName;

    /** Optional. Absent, it is blank — the same coercion {@link BssSpecialItemFactory} applies. */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The behaviour discriminator, bound to {@link BssSpecialKind}.
     *
     * <p>Re-keyed from the monolith's {@code type:}, and it is a genuine addition rather than a
     * rename: the monolith resolved it through {@code AbstractItem.TYPE_MAP}, a static
     * {@code HashMap} that two further classes mutated at class-load time and whose
     * {@code getObjectType} <b>threw</b> for an unregistered class. A missing key in that map
     * returned {@code null} and the item was not an instance of anything. Here the enum makes a
     * wrong value a {@code reload()} failure naming the entry, and makes
     * {@link BssSpecialItemHandler}'s switch exhaustive.
     */
    @NotNull
    private BssSpecialKind kind;

    /**
     * The monolith's {@code JellyBeans.beansAmount}: {@code 6}, and the only per-use number in the
     * family.
     *
     * <p>It counts <b>bean spawns</b>, not stack size, which is why it lives here and not on
     * {@link BssSpecialItem}. The monolith's own split is the evidence:
     * {@code UsableItemService.useItem} loops {@code min(item.getAmount(), 10)} — the stack — and
     * calls the listener once per iteration, and {@code JellyBeansManager} then loops
     * {@code beansAmount} times <em>inside</em> one activation. Two different counts, and this
     * platform's {@link dev.matswuuu.simulator.game.CountableItem#getQuantity()} is the outer one.
     *
     * <p>Zero means "absent", and the getter turns it into one, because the monolith's file omits it
     * for four of five entries and {@code 0} must not become "spawn no beans at all" by accident if
     * a value is ever written out explicitly.
     */
    private long beansAmount;

    /**
     * The monolith's line, verbatim: {@code beansAmount == 0 ? 1 : beansAmount}.
     *
     * <p>Written out rather than inherited from {@code @Data} — Lombok does not generate a getter
     * for a method that already exists, which is what keeps the YAML's absent key and a literal
     * {@code 0} indistinguishable.
     */
    public long getBeansAmount() {
        return beansAmount == 0 ? 1 : beansAmount;
    }

    @Override
    public boolean supports(GameObject object) {
        // AmuletDefinition's class check, and for AmuletDefinition's reason: normalize() is called
        // with whatever the factory produced and the factory is chosen by definition type, so the
        // only way a wrong type arrives is a future sibling reusing this definition.
        if (!(object instanceof BssSpecialItem)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    /**
     * The stack a freshly created item gets, which is one and is never read from config.
     *
     * <p>The monolith's {@code AbstractItem.amount} defaulted to {@code 0} and was set by whatever
     * granted the item; this platform's {@code ShopProductDefinition.quantity} defaults to one and
     * {@code BoosterItemFactory} carries no quantity at all, so one is the convention and putting it
     * in a definition would be a fifth thing the five files do not say.
     */
    public BigNumber initialQuantity() {
        return BssSpecialItem.one();
    }

}
