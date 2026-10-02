package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.stat.HasStats;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * The base of every Beeswarm item, and the platform's {@link GameObject} + {@link HasStats} pair
 * put together. {@link BssTool}, {@link BssArmor} and {@link BssAmulet} are the three subtypes this
 * project shipped through Wave 2, and {@link dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler}
 * is the fourth — the monolith's sprinkler family, which was a sibling of those three and is now one
 * here.
 *
 * <p>There is no ported item registry here, and that is a decision rather than an omission. The
 * monolith had {@code ItemService} (99 LOC) + {@code ItemConfiguration} (81) + {@code ItemMixin}
 * (56) + a 22-entry static {@code AbstractItem.TYPE_MAP} that two more classes mutated at
 * class-load time. All four are superseded by {@code GameObject.REGISTRY} +
 * {@code GameObjectService} + {@code GameObjectDefinition} + {@code GameObjectFactory} +
 * {@code GameObjectDocument}, which are already built, already hot-reloading and already
 * validated. Porting the registry would have given Beeswarm two of each.
 *
 * <p><b>No {@code slot} field, but an abstract {@link #getSlot()}.</b> The slot is on the subtypes
 * and the accessor is on the base, because the two disagree about <em>how</em>: {@link BssTool}'s
 * is a {@code final} constant because a tool <em>is</em> the tool slot, {@link BssAmulet}'s is a
 * {@code final} constant for the same reason, while {@link BssArmor}'s is a mutable definition field
 * because the monolith's {@code ArmorItem} was one class for all 34 pieces across four slots. A field
 * here could satisfy none of the three without becoming non-final, which would have silently given
 * {@code BssTool} and {@code BssAmulet} setters the compiler currently refuses to generate.
 *
 * <h2>What is deliberately absent</h2>
 *
 * <ul>
 *   <li><b>{@code TYPE}.</b> {@code BoosterItem} and {@code StatBoosterItem} each carry one
 *       because the platform's {@code getSection} switches on them. {@code BssTool.TYPE},
 *       {@code BssArmor.TYPE} and {@code BssAmulet.TYPE} are the only type strings in this family and
 *       they are what {@code SimulatorPlayerInventory.getSection} falls through to {@code OTHER} on,
 *       so an abstract base with no instances must not claim one.</li>
 *   <li><b>{@code amount} / {@link dev.matswuuu.simulator.game.CountableItem}.</b> A tool is a
 *       singleton per name, not a stack. The monolith's {@code ItemModifier} hardcoded
 *       {@code getAmount() = 1} for the same reason — and so did {@code Amulet}, which is the
 *       correction this slice makes: an earlier draft of this comment said an amulet "does need a
 *       stack count", on the strength of {@code Amulet.getAmount()} existing. It does not:
 *       {@code AmuletService.giveAmulet} adds exactly one, {@code AmuletMap} caps the stash at 50
 *       <em>objects</em>, and {@code SimulatorPlayerInventory.addItem}'s {@code CountableItem} branch
 *       would merge two same-named amulets into one stack — destroying the level and the identity
 *       that are the entire reason {@link BssAmulet} is a third type. An amulet is a singleton per
 *       instance, exactly like a tool.</li>
 *   <li><b>{@link dev.matswuuu.simulator.game.IdentifiableGameObject}.</b> Two players holding the
 *       {@code scooper} hold the same tool, and two holding the same mask hold the same mask, so
 *       neither needs a per-instance UUID. {@link BssAmulet} is the one that does and it implements
 *       it — its buffs are rolled, so two players' amulets of one definition are different objects.
 *       See that class.</li>
 * </ul>
 *
 * <p><b>{@link #getStats()} is the live list, not a copy.</b> That is the same contract
 * {@code SimulatorPlayer}'s own aura and pet providers rely on — {@code getStatValue} only reads
 * what a provider returns, and the providers are re-evaluated on every cache miss. It is also
 * what makes {@code normalize} cheap. The monolith's {@code Stative.getStats()} returned copies,
 * but its readers ({@code ToolManager}, {@code CalculationUtil}) only read too, so no behaviour
 * changes. Anything that needs a mutable stat must copy it first, as
 * {@code FlatStat.copy()} is for.
 *
 * <p><b>One exception, and {@link BssAmulet} documents it:</b> its {@code stats} is <em>derived</em>
 * from a second, persisted list, so writing to it directly desynchronises the two. The other two
 * subtypes have no such list and the live-list contract is unconditional for them.
 */
@Data
public abstract class BssItem implements GameObject, HasStats {

    private String name;
    private String displayName;

    /**
     * The empty string unless the config says otherwise, and the empty string is the monolith's
     * own value: {@code EquipableItem.getDescription()} overrode {@code AbstractItem}'s i18n
     * fallback with {@code return ""} for every equipable, so a tool's description carried nothing
     * and its tooltip was its stat lines. {@link ToolItemFactory#normalize} coerces a missing
     * definition value to {@code ""} rather than leaving it null, so a client never has to render
     * a null. See {@link #getExtraDescription()}.
     */
    private String description = "";

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The monolith's {@code EquipableItem.buffs : Map<String, Stat>}, as a list.
     *
     * <p>It is a list rather than a map because the monolith's key was the stat's {@code name}
     * in all 20 tools, verbatim and without exception — a keyed map would be a second place for
     * the same string to live and disagree with itself. {@link dev.matswuuu.simulator.stat.Stat}
     * carries the name, and {@code Stat.canMerge} compares that name, so one is enough.
     */
    private List<Stat> stats = new ArrayList<>();

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    /**
     * The stats as the client sees them, sorted by name. {@link HasStats#getDisplayStats()}
     * already does this; it is wired to {@link GameObject#getExtraDescription()} so a tool's
     * tooltip is its buff lines and nothing invented.
     *
     * <p>Every line is {@code Stat.getWithName()}, which is {@code displayName + " " + colour +
     * value} — so a stat that {@code StatService.enrich} never touched renders the literal string
     * {@code "null +800"}. That is why {@link ToolItemFactory#normalize} enriches every buff: a
     * missing {@code enrich} is not a cosmetic difference, it is a blank stat screen.
     */
    @Override
    public List<String> getExtraDescription() {
        return getDisplayStats();
    }

    /**
     * The one slot this item can be equipped in — never null for a tool, and non-null for armour
     * from the moment a factory or a document has written it.
     *
     * <p><b>Declared here as an abstract accessor with no field behind it.</b> There is no
     * {@code slot} field on this class, because there is no such thing as a base item that is not
     * equippable: {@code BssTool} needs a {@code final} constant so {@code @Data} generates no
     * setter, and {@code BssArmor} needs a mutable field its definition writes. A field here could
     * satisfy neither without becoming non-final, which would have silently handed
     * {@code BssTool} a setter the compiler currently refuses to generate. An abstract method
     * satisfies both, and it makes "every value of the equipment map knows its slot" a
     * compile-time contract: {@code Map<EquipmentSlot, String>} is keyed by the enum and holds
     * items resolved out of the inventory, so every consumer would otherwise have to instanceof.
     *
     * <p>Nullable only for a {@link BssArmor} restored from a document written before its
     * {@code slot} field existed, which {@link BssEquipment#equip} refuses rather than writing
     * through — an {@code EnumMap.put(null, …)} answers {@code null} on the next read, which is an
     * equipped-looking slot that grants nothing.
     */
    public abstract EquipmentSlot getSlot();

}
