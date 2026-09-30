package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * One armour piece as {@code armor.yml} declares it: the monolith's
 * {@code armor/hat.yml}, {@code bag.yml}, {@code belt.yml} and {@code boots.yml} entries,
 * re-keyed and re-typed.
 *
 * <p>A {@link GameObjectDefinition} rather than a {@link GameObject} on purpose — that is the
 * platform's split ({@code AlienEggDefinition} → {@code AlienEgg}, {@code OrePickaxeDefinition}
 * → {@code OrePickaxe}) and it is what keeps a live item from aliasing a shared config bean. The
 * counterpart is {@link ArmorItemFactory}.
 *
 * <h2>{@link #stats} is a fixed {@code List<Stat>}, not a {@code StatRangeSet}, for the same
 * reason {@link ToolDefinition}'s is</h2>
 *
 * <p>All 154 of the monolith's armour buffs are single scalars — a gummy-mask's
 * {@code BUBBLE_POLLEN} is 0.25 on every server, every player, every swing. A
 * {@code dev.matswuuu.simulator.stat.range.StatRangeSet} is a <em>roll</em>:
 * {@code random()} shuffles its ranges and takes {@code count.random()} of them, which is what
 * the monolith's {@code StatItemModifierDefinition} needed for a modifier granting a random
 * subset. Expressing a balance constant as a range would turn it into a dice roll.
 * {@code StatRangeSet} belongs to the modifier slice, not this one.
 *
 * <p>Consequently every buff carries the platform's {@code type:} already on it, so
 * {@code StatMixin} resolves it and {@code ConfigResourcesTest} can check it against
 * {@code simulator.stat}. <b>Fourteen of the 25 stat names the armour grants are {@code flat}
 * where the monolith said {@code percentage}, and {@code DEFENSE} is {@code percent} where the
 * monolith said {@code progressive} and bound to nothing at all.</b> The authority is
 * {@code simulator.stat} and the platform drops a mismatch silently — see {@code armor.yml}'s
 * header for the full table and for the one place a number changed meaning.
 *
 * <h2>No {@code pattern} field, and not an empty one</h2>
 *
 * <p>{@link ToolDefinition#pattern} is the client-side swing animation and is
 * {@code @NotBlank} because a tool without one cannot animate. Armour has no swing, and the 34
 * entries would all have to leave an optional field empty. An absent field is a fact about the
 * type; an empty one is a value every entry has to be reminded of.
 */
@Data
public class ArmorDefinition implements GameObjectDefinition<BssArmor> {

    @NotBlank
    private String name;

    /** Optional. Absent, a piece's display name falls back to {@link #getName()}. */
    private String displayName;

    /** Optional. Absent, a piece's description is blank — see {@link BssItem#getDescription()}. */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The monolith's {@code part}, re-keyed as {@code slot:}. Typed rather than a String, which
     * is the whole of what makes a per-entry slot safe: Jackson resolves the constant by name,
     * so {@code HEAD} or {@code hat} is a bind failure at {@code reload()} — a boot failure —
     * rather than a piece that equips nowhere. {@code TOOL} is a legal {@code EquipmentSlot} and
     * an illegal armour slot, so {@code BssArmorConfig.getDefinitions()} rejects that by name.
     *
     * @see BssArmor
     * @see EquipmentSlot#isArmor()
     */
    @NotNull
    private EquipmentSlot slot;

    @NotEmpty
    private List<@Valid @NotNull Stat> stats;

    @Override
    public boolean supports(GameObject object) {
        // The class check is AlienEggDefinition's and ToolDefinition's, and it is not decoration:
        // normalize() is called with whatever the factory produced, and the factory is chosen by
        // definition type, so the only way a wrong type arrives is a future sibling reusing this
        // definition. Comparing names alone would then re-apply a hat's config to a sprinkler.
        if (!(object instanceof BssArmor)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}
