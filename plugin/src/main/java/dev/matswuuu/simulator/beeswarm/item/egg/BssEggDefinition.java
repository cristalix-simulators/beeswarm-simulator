package dev.matswuuu.simulator.beeswarm.item.egg;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * One egg as {@code egg.yml} declares it, or as {@link BssCertainEggConfig} generates it.
 *
 * <p>A {@link GameObjectDefinition} rather than a {@link GameObject}, which is the platform's split
 * and the reason {@link BssEggFactory} exists — the same one
 * {@link dev.matswuuu.simulator.beeswarm.item.ToolDefinition} documents.
 *
 * <h2>What the monolith's four {@code egg.yml} entries actually held</h2>
 *
 * <pre>{@code
 * item.base.egg.list:
 *   - {type: egg, name: basic-egg,   rarity: COMMON}
 *   - {type: egg, name: silver-egg,  rarity: RARE}
 *   - {type: egg, name: gold-egg,    rarity: EPIC}
 *   - {type: egg, name: diamond-egg, rarity: LEGENDARY}
 * }</pre>
 *
 * <p>Three keys each, all four entries, verbatim. So the <b>four names are the whole file</b> and they
 * are not touched: {@code basic-egg}, {@code silver-egg}, {@code gold-egg} and {@code diamond-egg} are
 * what {@code GameObjectService} keys definitions by, what the shop's {@code productId} would name,
 * and what the four {@code certain-egg-*} entries the generator produces must not collide with.
 * {@code configs/shop.yml} has {@code gold-egg} and {@code basic-egg} commented out of its omitted
 * list, and those lines become live products the day this family is registered.
 *
 * <h2>{@link #kind} is not the monolith's {@code type:} string</h2>
 *
 * <p>The monolith resolved {@code type: egg} through {@code AbstractItem.TYPE_MAP} and the generated
 * entries' {@code type: certain-egg} through the same map. Here {@code kind:} is bound to
 * {@link BssEggKind}, so a typo is a {@code reload()} failure naming the entry rather than an egg
 * nothing can hatch, and {@link BssEggHatchService}'s branch on it is exhaustive — a third kind will
 * not compile without touching it.
 *
 * <h2>{@link #certainEgg(BssBeeType)} is the monolith's {@code CertainEggConfiguration}, verbatim</h2>
 *
 * <p>That class was an {@code ItemProvider}: a config-time generator that ran once, read every bee
 * type, and put a {@code Map<String, JsonObject>} entry per type into the item registry. There is no
 * provider here, and there does not need to be one — {@link BssCertainEggConfig} is the same work
 * expressed as a {@code GameObjectConfig} whose {@code getDefinitions()} is computed, which is the
 * platform's own extension point for exactly this.
 */
@Data
public class BssEggDefinition implements GameObjectDefinition<BssEgg> {

    /**
     * The item name, and the string {@code GameObjectService} indexes the definition by.
     *
     * <p>For a {@link BssEggKind#CERTAIN} egg this is {@link #CERTAIN_EGG_PREFIX} plus the bee type's
     * own name, which is the monolith's {@code I18NPattern.CERTAIN_EGG_NAME_PATTERN} — the pattern
     * {@code "certain-egg-%s"}, unchanged. Its forty i18n entries name forty certain eggs for
     * <b>thirty-seven</b> bee types: {@code cobalt}, {@code crimson} and {@code festive} have a
     * localized name and no bee type, so the monolith never generated them either.
     */
    @NotBlank
    private String name;

    /** Optional. Absent, an egg's display name falls back to {@link #getName()}. */
    private String displayName;

    /**
     * Optional, and absent from all four shipped entries. The factory coerces it to {@code ""}; see
     * {@link BssEgg} on why there is nothing to put here.
     */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    @NotNull
    private BssEggKind kind;

    /**
     * What a {@link BssEggKind#RANDOM} egg rolls over. {@code null} for a
     * {@link BssEggKind#CERTAIN} one, and {@link BssEggHatchService} refuses a {@code RANDOM} egg
     * that has none.
     */
    private BssBeeRarity rarity;

    /**
     * The one bee type a {@link BssEggKind#CERTAIN} egg hatches. {@code null} for a
     * {@link BssEggKind#RANDOM} one.
     *
     * <p>Not validated against {@code configs/bee.yml} here — the bean cannot see that config, and
     * {@link BssCertainEggConfig} generates this field from it anyway, so the only way it can name a
     * type that does not exist is a hand-written {@code kind: CERTAIN} entry in {@code egg.yml}. That
     * one is refused at hatch time, by name.
     */
    private String beeType;

    /**
     * The monolith's {@code I18NPattern.CERTAIN_EGG_NAME_PATTERN}, verbatim: {@code "certain-egg-%s"}.
     *
     * <p>Kept as a constant rather than inlined at the one call site because it is a name other
     * things have to agree with — {@code BssEggHatchService} builds the give-back item name from the
     * same pattern, and the four {@code certain-egg-*} names the donate menu priced in the monolith
     * are this string plus a species key.
     */
    public static final String CERTAIN_EGG_PREFIX = "certain-egg-";

    /**
     * The certain egg for one bee type, as {@code CertainEggConfiguration} generated it.
     *
     * <p>Three of the monolith's four generated keys, and the fourth deliberately not: the name
     * ({@link #CERTAIN_EGG_PREFIX} plus the species), the {@code beeType} it hatches, and the
     * {@link BssEggKind#CERTAIN} kind. The description is the omitted one — it was
     * {@code I18N.BEESWARM_ITEM_CERTAIN_EGG_DESCRIPTION} interpolated with a localized bee name, and
     * there is no i18n layer here. See {@link BssEgg#getExtraDescription()}.
     *
     * <p>Neither display field is set, for the same reason {@code egg.yml} sets none: the picture came
     * from the item-name convention and the display name from {@code I18NPattern}.
     */
    public static BssEggDefinition certainEgg(BssBeeType beeType) {
        if (beeType == null) {
            throw new IllegalArgumentException("beeType");
        }
        BssEggDefinition definition = new BssEggDefinition();
        definition.setName(certainEggName(beeType.getName()));
        definition.setKind(BssEggKind.CERTAIN);
        definition.setBeeType(beeType.getName());
        return definition;
    }

    /**
     * The item name a certain egg for {@code beeTypeName} has.
     *
     * <p>A method rather than only the constant because the transform path needs the same string and
     * two {@code String.format} calls that have to agree are exactly the pair this removes.
     *
     * <p><b>No case folding.</b> The monolith's {@code CERTAIN_EGG_NAME_PATTERN.formatted(beeName)}
     * interpolated {@code type.getName()} as it stood, and all thirty-seven shipped names are already
     * lower case, so a {@code toLowerCase} here would be invisible today and a silent rename of a
     * hypothetical mixed-case species tomorrow.
     */
    public static String certainEggName(String beeTypeName) {
        return CERTAIN_EGG_PREFIX + beeTypeName;
    }

    @Override
    public boolean supports(GameObject object) {
        // ToolDefinition's class check, and for ToolDefinition's reason: normalize() is called with
        // whatever the factory produced and the factory is chosen by definition type, so the only way
        // a wrong type arrives is a future sibling reusing this definition. Comparing names alone
        // would then re-apply an egg's config to a treat or a sprinkler.
        if (!(object instanceof BssEgg)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}