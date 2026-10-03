package dev.matswuuu.simulator.beeswarm.item.other;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * One {@code other} item as {@code otherItem.yml} declares it: the monolith's
 * {@code item.base.other.list} entry, re-keyed.
 *
 * <p>It is a {@link GameObjectDefinition} rather than a {@link GameObject} on purpose — that is the
 * platform's split ({@code AlienEggDefinition} → {@code AlienEgg},
 * {@code OrePickaxeDefinition} → {@code OrePickaxe}) and it is what keeps a live
 * {@link BssOtherItem} from aliasing a shared config bean. The counterpart is
 * {@link BssOtherItemFactory}.
 *
 * <h2>It is the third definition in this project with no {@code stats}, and the emptiness is the
 * port</h2>
 *
 * <p>{@code ToolDefinition}, {@code ArmorDefinition} and {@code AmuletDefinition} all carry a
 * {@code List<Stat>}; {@code BssSpecialItemDefinition} carries a rolled {@code StatRangeSet}. This one
 * carries <b>nothing</b>, and the monolith's reason is the strongest kind there is: its whole body was
 * {@code public class InventoryItem extends AbstractItem implements Inventoriable {}} — a name, and an
 * empty {@code ItemCategory} default.
 *
 * <p>The consequence is a test assertion rather than a config entry: this prefix grants no stat, so it
 * must stay out of {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES}, which
 * <em>fails</em> any listed prefix yielding zero references. Listing it would be a build failure, not
 * coverage. {@code BssOtherItemWiringTest} asserts the negative from both sides — no {@code Stat}
 * field through the whole hierarchy, and the prefix absent from the guard's list read as a
 * <b>value</b> off {@code ConfigResourcesTest} rather than as a line of source.
 *
 * <h2>No quantity here, and that is the difference from {@code TreatDefinition}</h2>
 *
 * <p>{@code TreatDefinition} declares {@code bond} because a treat is worth a number and the number is
 * config. An {@code other} item has no config-driven number at all — the stack count is the player's,
 * it lives in {@link BssOtherItemDocument}, and {@link BssOtherItemFactory#create} seeds it to
 * {@link BssOtherItem#one()}. Putting a quantity on the definition would make {@code normalize} a
 * candidate for resetting it on every login and every {@code /sim reload}, which is the one thing
 * {@code TreatItemFactory}'s and {@code BssSpecialItemFactory}'s comments both say must not happen.
 */
@Data
public class BssOtherItemDefinition implements GameObjectDefinition<BssOtherItem> {

    @NotBlank
    private String name;

    /** Optional. Absent, an {@code other} item's display name falls back to {@link #getName()}. */
    private String displayName;

    /** Optional. Absent, an {@code other} item's description is blank; see {@link BssOtherItem}. */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    @Override
    public boolean supports(GameObject object) {
        // TreatDefinition's class check, ArmorDefinition's, AmuletDefinition's and
        // BssEggDefinition's, and for the same reason: normalize() is called with whatever the
        // factory produced and the factory is chosen by definition type, so the only way a wrong type
        // arrives is a future sibling reusing this definition. Comparing names alone would then
        // re-apply an `other` item's config to a treat.
        if (!(object instanceof BssOtherItem)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}
