package dev.matswuuu.simulator.beeswarm.item.egg;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The monolith's {@code dev.matswuuu.beeswarm.data.item.egg.Egg} and
 * {@code dev.matswuuu.beeswarm.data.item.egg.CertainEgg} as one {@link GameObject}.
 *
 * <p>It is a <b>sibling</b> of {@link dev.matswuuu.simulator.beeswarm.item.BssItem}, not a subtype,
 * and for the reason {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem} is one: an
 * egg is not equippable and it grants no stat while it is held. It is also not
 * {@code HasStats}, so it has no {@code stats} list and {@code HasStats.getDisplayStats()} plays no
 * part in its tooltip.
 *
 * <h2>It is NOT a {@code CountableItem}, and that is a divergence from the monolith</h2>
 *
 * <p>The monolith's {@code Egg} extended {@code AbstractItem}, which carried {@code long amount}, so
 * a stack of five basic eggs was a stack. {@link dev.matswuuu.simulator.game.CountableItem} is the
 * platform's version of that field, and it is load-bearing for exactly one thing:
 * {@code UseItemHandler.takeItem} subtracts from a stack when the object is countable and
 * <b>removes the whole entry</b> when it is not.
 *
 * <p>An egg is not countable here for the reason a tool is not: two players holding {@code basic-egg}
 * hold the same egg, and there is no per-instance state for a second copy to differ in. The decisive
 * point is that <b>nothing on this platform reads an egg's quantity</b>, because nothing can use an
 * egg — see {@link BssEggHatchService}, which has no caller. {@code BssSpecialItem} is countable
 * because the platform's own use handler already existed and reads {@code getQuantity()}; there is no
 * such reader for an egg, and adding the field would be a promise about a use path that does not
 * exist. The wave that wires the egg's use listener decides this, and if it reuses a
 * {@code UseItemHandler}-shaped path it must make this countable <em>first</em> or one press will
 * consume the player's whole stack.
 *
 * <h2>The two payload fields are mutually exclusive, and nothing at bind time can say so</h2>
 *
 * <p>{@link #rarity} is meaningful for {@link BssEggKind#RANDOM} and {@code null} for
 * {@link BssEggKind#CERTAIN}; {@link #beeType} is the reverse. {@code rarity} carries {@code @NotNull}
 * and {@code beeType} does not, because {@link BssEgg#kind} is the only one of the three that is
 * always present — the shipped {@code egg.yml} gives every entry a rarity and no certain egg has one,
 * and making either of the other two non-null would reject half the catalogue at
 * {@code reload()}.
 *
 * <p>So a {@code RANDOM} egg with a {@code beeType}, or a {@code CERTAIN} one without, binds and
 * validates. {@link BssEggHatchService} is where that is caught, and it catches it by refusing the
 * hatch rather than by throwing.
 *
 * <h2>No texture, and no description, in either kind</h2>
 *
 * <p>The monolith's {@code ItemConfiguration} set four keys on each of the four {@code egg.yml}
 * entries — {@code type}, {@code name} and {@code rarity}, and that is all three of them — and its
 * {@code CertainEggConfiguration} set four on each generated entry: {@code type}, {@code name},
 * {@code description} and {@code beeType}. Both drew the egg's picture from the item-name convention
 * ({@code resources/textures/item/egg/basic-egg.png}), not from a config key, and both local display
 * names through {@code I18NPattern}, which this project has no equivalent of.
 *
 * <p>So this class carries {@link #textureDisplay} and {@link #itemDisplay} as the other three item
 * families do — they are the platform's shape and a future texture pass sets them — and the shipped
 * files leave them null. Inventing a {@code simulator:textures/...} path for an egg would be a claim
 * about the resource pack that nothing here can check.
 *
 * <p>{@link BssEggFactory} applies the same two fallbacks the other three factories do: a missing
 * display name becomes the slug, a missing description becomes {@code ""}.
 */
@Data
public class BssEgg implements GameObject {

    /**
     * The section string, {@code "egg"}, for <b>both</b> kinds.
     *
     * <p>Not {@code "egg"} and {@code "certain-egg"} as the monolith's {@code TYPE_MAP} had them: see
     * {@link BssEggKind#monolithType()} for why the two are not the same string on this platform.
     * {@code SimulatorPlayerInventory.getSection} answers {@code other} for it, like every Beeswarm
     * type, so it is not a limit the game reads — it is the string
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY} key on, and the one both
     * persisted eggs are written with.
     */
    public static final String TYPE = "egg";

    private String name;
    private String displayName;

    /** Empty unless the config says otherwise; see the class comment on the description. */
    private String description = "";

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * Which of the two eggs this is. Not {@code null} on a live egg: a restored egg gets it from
     * {@link BssEggFactory#normalize} on every login.
     */
    @NotNull
    private BssEggKind kind;

    /**
     * What a {@link BssEggKind#RANDOM} egg rolls over, and {@code null} for a
     * {@link BssEggKind#CERTAIN} one.
     *
     * <p>Nullable on purpose — see the class comment. A {@code null} on a {@code RANDOM} egg is
     * refused at hatch time rather than at bind time.
     */
    private BssBeeRarity rarity;

    /**
     * The one bee type a {@link BssEggKind#CERTAIN} egg hatches, and {@code null} for a
     * {@link BssEggKind#RANDOM} one.
     *
     * <p>The monolith's {@code CertainEgg.beeType}, verbatim: the species key from
     * {@code configs/bee.yml}, which is the same string {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry#getType()}
     * holds. That is what makes a certain egg and a random egg interchangeable after hatching.
     */
    private String beeType;

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    /**
     * Empty, and that is a claim rather than a default — the same claim
     * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem#getExtraDescription()} makes.
     *
     * <p>An egg's whole content is what it hatches, which the client learns from the hatch response
     * and not from a tooltip line. The one thing the monolith put in a certain egg's description —
     * {@code I18N.BEESWARM_ITEM_CERTAIN_EGG_DESCRIPTION} interpolated with a localized bee name — is
     * an i18n string, and this project has no i18n layer.
     */
    @Override
    public List<String> getExtraDescription() {
        return List.of();
    }

}