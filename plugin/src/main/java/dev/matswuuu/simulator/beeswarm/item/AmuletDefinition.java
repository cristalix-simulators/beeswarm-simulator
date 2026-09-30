package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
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
 * One amulet as {@code amulet.yml} declares it: the monolith's seventeen entries from
 * {@code beeswarm/amulet/{ant,shell,star,moon,king-beetle}.yml}, re-keyed.
 *
 * <p>A {@link GameObjectDefinition} rather than a {@link GameObject} on purpose — that is the
 * platform's split ({@code AlienEggDefinition} → {@code AlienEgg},
 * {@code OrePickaxeDefinition} → {@code OrePickaxe}) and it is what keeps a live amulet from
 * aliasing a shared config bean. The counterpart is {@link AmuletItemFactory}.
 *
 * <h2>The one definition in this family that describes <em>ranges</em>, and why</h2>
 *
 * <p>{@link ToolDefinition#stats} and {@link ArmorDefinition#stats} are fixed
 * {@code List<Stat>}s, and both classes argue at length that a
 * {@link dev.matswuuu.simulator.stat.range.StatRangeSet} is the wrong shape for them because a
 * balance constant must not become a dice roll. <b>That argument does not transfer, and the
 * difference is the whole reason the amulet is a third type.</b> A tool's {@code TOOL_SPEED} is 800
 * on every server, every player, every swing; an amulet's {@code WHITE_POLLEN} is drawn from
 * {@code -0.1 … 0.3} once, when the amulet is created, and never again. So:
 *
 * <ul>
 *   <li>the <b>config</b> holds ranges, because a range is the balance number for a rolled
 *       buff;</li>
 *   <li>the <b>instance</b> holds the rolled values, in {@link BssAmulet#getOriginalStats()},
 *       persisted by {@link BssAmuletDocument} — which is why {@link AmuletItemFactory#normalize}
 *       re-applies everything <em>except</em> the stats.</li>
 * </ul>
 *
 * <p>That is the whole reason {@link BssAmulet} is not a {@link BssTool} with a different name,
 * and it is a shape difference rather than a naming one: a tool's document may store its name
 * alone and a mask's name and slot, and an amulet's document has to store the rolled numbers too.
 *
 * <h2>{@link #buffsAmount} is the monolith's default rule, kept</h2>
 *
 * <p>The monolith's {@code AmuletDefinition.getBuffsAmount()} was
 * {@code buffsAmount == 0 ? ceil(buffs.size() / 2) : buffsAmount}, and nine of the seventeen
 * entries rely on it — every ant and the moon amulet declare no {@code buffsAmount} at all. The
 * field is therefore a nullable-in-fact {@code int} where {@code 0} means "absent", and the getter
 * below is the monolith's line. {@link BssAmuletConfig#getDefinitions()} rejects a
 * {@code buffsAmount} outside {@code 1 … buffs.size()}, because the roll takes
 * {@code subList(0, count)} and an out-of-range count is an
 * {@link IndexOutOfBoundsException} at generation time rather than a boot failure.
 *
 * <h2>The types are ours, not the monolith's</h2>
 *
 * <p>The monolith's amulet buff had <b>no type at all</b>: {@code AmuletService.generate} built
 * the stat through {@code statService.getStat(name, value)}, so the type came from the player's
 * stat registry rather than from the buff. Nine of the nineteen names {@link #buffs} grant are
 * {@code flat} here where that registry said {@code percentage}, and four are {@code percent}
 * where it said {@code progressive} — a type that does not bind from YAML at all. Every
 * {@link AmuletBuff#getRange()} therefore carries the platform's {@code type:}, so
 * {@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} can check it, and a buff
 * whose type disagreed with {@code simulator.stat} would be dropped silently rather than granted.
 * {@code configs/amulet.yml} has the full table.
 */
@Data
public class AmuletDefinition implements GameObjectDefinition<BssAmulet> {

    @NotBlank
    private String name;

    /** Optional. Absent, an amulet's display name falls back to {@link #getName()}. */
    private String displayName;

    /** Optional. Absent, an amulet's description is blank — see {@link BssItem#getDescription()}. */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The monolith's {@code key: ANT_AMULET}, renamed and narrowed — see {@link AmuletKind}. It is
     * the generation subsystem's discriminator, not a slot: {@link BssAmulet}'s
     * {@link #getSlot()} is the {@link EquipmentSlot#AMULET} constant and every amulet shares it.
     */
    @NotNull
    private AmuletKind kind;

    /**
     * How many of {@link #buffs} the roll takes. {@code 0} means "absent", and
     * {@link #getBuffsAmount()} turns that into the monolith's {@code ceil(buffs.size() / 2)}.
     */
    private int buffsAmount;

    @NotEmpty
    private List<@Valid @NotNull AmuletBuff> buffs = List.of();

    /**
     * The monolith's {@code AmuletDefinition.getBuffsAmount()}, verbatim:
     * {@code buffsAmount == 0 ? (int) Math.ceil(buffs.size() / 2D) : buffsAmount}.
     *
     * <p>Written out rather than inherited from {@code @Data}, and Lombok does not generate a
     * getter for a method that already exists — so this is the only one, which is what keeps the
     * YAML's absent key and a literal {@code 0} indistinguishable, exactly as they were in the
     * monolith.
     */
    public int getBuffsAmount() {
        return buffsAmount == 0 ? (int) Math.ceil(buffs.size() / 2D) : buffsAmount;
    }

    @Override
    public boolean supports(GameObject object) {
        // The class check is AlienEggDefinition's, ToolDefinition's and ArmorDefinition's, and it
        // is not decoration: normalize() is called with whatever the factory produced, and the
        // factory is chosen by definition type, so the only way a wrong type arrives is a future
        // sibling reusing this definition. Comparing names alone would then re-apply a moon
        // amulet's config to a sprinkler.
        if (!(object instanceof BssAmulet)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}
