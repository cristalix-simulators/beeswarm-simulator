package dev.matswuuu.simulator.beeswarm.field.sprout.config;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The seven sprout tables with the monolith's inheritance already applied. The monolith's
 * {@code SproutConfiguration.sproutsJson} {@code @Bean} — the GSON {@code JsonObject} map, the
 * jgrapht topological sort and the four hand-written merge helpers — with the graph library and the
 * JSON library replaced by a depth order and real classes.
 *
 * <h2>What the monolith's {@code @Bean} did, in order</h2>
 *
 * <ol>
 *   <li>read the merged tree's {@code sprout.type} object, keyed by kind name;</li>
 *   <li>built a jgrapht graph with an edge from every kind to its {@code parent};</li>
 *   <li>took a {@code TopologicalOrderIterator} over it — parents first — and <b>reversed</b> it, so
 *       the walk went <b>children before parents</b>;</li>
 *   <li>for each kind with a parent, merged that parent's already-merged object into it;</li>
 *   <li>for each kind, replaced its {@code fields} with a {@code reward} object mapping field name
 *       to that field's {@code itemDrop}.</li>
 * </ol>
 *
 * <h2>Step 3 is the whole algorithm, and it says parents must resolve first</h2>
 *
 * <p>{@code TopologicalOrderIterator} yields a vertex before the vertices it points at, and this
 * graph's edges point from a kind to its {@code parent} — so the iterator's order already had every
 * parent ahead of its children. The {@code .reversed()} on line three is a no-op for correctness
 * (children and parents of the same kind cannot be interleaved in either direction) and is carried
 * here only because it was there.
 *
 * <p>What the order <em>is</em> load-bearing for is the accumulation. Because a kind is merged into
 * <em>after</em> its parent has already absorbed the parent's own parent, the chain builds in one
 * pass: {@code raresprout} is enriched from a bare {@code commonsprout},
 * {@code epicsprout} is enriched from a {@code raresprout} that already carries the common rows, and
 * by the time {@code emeraldsprout} is reached its table is four generations deep. Walking it the
 * other way — each kind writing into its children — produces the same answer only if every edge is
 * written twice, which is not what the monolith did.
 *
 * <p>Sorting by distance from a root is that order exactly, so that is what {@link #resolve} does.
 * The shipped graph is a forest of chains and one {@code parent} per node means it cannot be
 * anything else; a general DAG would need the walk this replaces. <b>An inverted comparator here is
 * not a cosmetic mistake:</b> with the depths sorted descending, the deepest kind resolves first and
 * finds its parent unresolved, and the whole config throws. That is what the first run of
 * {@code SproutConfigTest} found.
 *
 * <p><b>A {@code parent} that names a kind that does not exist, and a cycle, are both boot
 * failures.</b> The monolith's {@code TopologicalOrderIterator} threw on the cycle and left the
 * missing parent to be a {@code null} three methods later; both are named startup failures here
 * because each of them produces a sprout that pays nothing for a reason nobody would find.
 *
 * <h2>The quirk: a root kind with NO CHILD never sees its own top-level rows</h2>
 *
 * <p>This is the one place where reproducing the monolith matters more than fixing it, so it is
 * stated plainly. The monolith's {@code mergeJson(parent, child)} was the <b>only</b> caller of
 * {@code withDefaultDrop}, and it ran only for kinds that declare a {@code parent}. So a kind's
 * top-level {@code itemDrop} was folded into its fields at the moment its <b>first child</b> merged
 * — and for a kind that has no child, that moment never arrives.
 *
 * <p>And it arrives <em>retroactively</em> for one that does, which is the half that is easy to get
 * wrong. {@code setDrop} built each kind's {@code reward} map out of
 * {@code out.add(fieldName, obj.get("itemDrop"))} — a <b>live reference to the very array</b> the
 * enrichment then appended into. So enriching a root's fields also enriched the root's own reward,
 * after {@code setDrop} had already "finished" it. Concretely, in the shipped config:
 *
 * <ul>
 *   <li>{@code commonsprout} declares {@code treat 10-30}, {@code royal-jelly 1-3} and
 *       {@code ticket 1-2} at the top level, and <b>all three reach a common sprout's own reward</b> —
 *       but only because {@code raresprout} merged a few statements later. They also reach its four
 *       descendants, which is the ordinary inheritance.</li>
 *   <li>{@code gummysprout} declares {@code treat 10-20} and {@code ticket 1-2} at the top level
 *       and has no child, so <b>they reach nothing at all</b>.</li>
 *   <li>{@code moonsprout} declares {@code treat 30-20} and {@code ticket 3-2} at the top level and
 *       has no child either, so <b>those reach nothing</b> — which is why the one row in this config
 *       whose {@code min} exceeds its {@code max} has survived: nobody ever saw it pay.</li>
 * </ul>
 *
 * <p>The two childless roots still have full per-field tables of their own, so nothing is broken and
 * no sprout pays an empty reward — this is a balance defect, not a crash. It is carried because a
 * number in this file is the monolith's number until there is a stated reason otherwise, and because
 * {@code /sim reload} editing {@code gummysprout}'s top-level rows and expecting them to reach
 * anything would otherwise be a live, silent surprise. Giving a root its own enrichment is a
 * one-line change to {@link #resolve} and a balance change to every gummy and moon sprout.
 *
 * <p><b>Both halves of the mechanism are load-bearing and both are reproduced here:</b> the
 * enrichment mutates the parent's own lists ({@link #withDefaultDrop}), and the parent's stored
 * table <em>is</em> those lists rather than a copy. An implementation that copied would drop three
 * rows from every one of the five kinds that have a parent.
 *
 * <h2>Nothing here mutates the config it was built from</h2>
 *
 * <p>The monolith appended into its own bound {@code JsonArray}s. Here {@link #resolve} copies
 * every list before it merges, so resolving the same {@link SproutConfig} twice yields the same
 * answer — which is what makes the {@code /sim reload} contract work: {@code reload()} rebinds the
 * prefix into a <em>fresh</em> instance, so a service that reads {@link #tables()} per use gets the
 * reloaded data and never holds a half-merged structure from the previous one.
 *
 * <h2>Threading: no constraint of its own</h2>
 *
 * <p>{@link #resolve} is called from the composition root and from
 * {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService}'s constructor. Everything it
 * produces is immutable, so the result is safe to read from anywhere; the sweep that reads it is a
 * main-thread Bukkit task like every other.
 */
@Slf4j
public final class SproutTables {

    private final Map<String, Map<String, List<SproutDrop>>> tables;

    private SproutTables(Map<String, Map<String, List<SproutDrop>>> tables) {
        this.tables = tables;
    }

    /**
     * Applies the inheritance to every kind in {@code config}.
     *
     * @throws IllegalStateException naming the kind, if its {@code parent} names a kind this config
     *                               does not declare, or if the {@code parent} links form a cycle
     */
    public static SproutTables resolve(SproutConfig config) {
        Objects.requireNonNull(config, "config");
        Map<String, SproutDefinition> types = config.getTypes();

        // Depth ASCENDING, because the merge order is the algorithm: a kind is enriched from a
        // parent that has already absorbed the parent's own parent, so a parent must be resolved
        // before its child. See the class comment - and note that this is the plain topological
        // order, which is what jgrapht handed the monolith and which its `.reversed()` then
        // unwound for no reason this port can see.
        List<String> order = new ArrayList<>(types.keySet());
        order.sort((left, right) -> Integer.compare(depth(left, types), depth(right, types)));

        Map<String, Map<String, List<SproutDrop>>> resolved = new LinkedHashMap<>();
        for (String name : order) {
            SproutDefinition definition = types.get(name);
            String parentName = definition.getParent();
            if (parentName == null) {
                resolved.put(name, copyFields(definition.getFields()));
                continue;
            }
            Map<String, List<SproutDrop>> parent = resolved.get(parentName);
            if (parent == null) {
                throw new IllegalStateException("Sprout type '" + name + "' inherits from '"
                        + parentName + "', which was never resolved. This means the two kinds are in "
                        + "a parent cycle; the depth walk names the kind that starts it.");
            }
            resolved.put(name, merge(withDefaultDrop(parent, types.get(parentName).getItemDrop()),
                    withDefaultDrop(copyFields(definition.getFields()), definition.getItemDrop())));
        }
        // Frozen here rather than on the way out, so neither #tableFor nor #byKind can hand a
        // caller the mutable list the merge appended into. The merge is finished by this point and
        // no later resolve() sees this instance's lists.
        Map<String, Map<String, List<SproutDrop>>> frozen = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, List<SproutDrop>>> kind : resolved.entrySet()) {
            Map<String, List<SproutDrop>> fields = new LinkedHashMap<>();
            for (Map.Entry<String, List<SproutDrop>> field : kind.getValue().entrySet()) {
                fields.put(field.getKey(), Collections.unmodifiableList(field.getValue()));
            }
            frozen.put(kind.getKey(), Collections.unmodifiableMap(fields));
        }
        return new SproutTables(frozen);
    }

    /**
     * Distance from a root, following {@code parent} links.
     *
     * <p>A cycle is caught by the iteration cap rather than by a visited set, because the message
     * the caller needs is the kind that could not be resolved — and a cycle in a seven-entry config
     * is a person who typed {@code parent: raresprout} into {@code raresprout}.
     *
     * @throws IllegalStateException naming the kind and the chain it walked
     */
    private static int depth(String name, Map<String, SproutDefinition> types) {
        int depth = 0;
        String current = name;
        Set<String> walked = new LinkedHashSet<>();
        while (true) {
            if (!walked.add(current)) {
                throw new IllegalStateException("Sprout type '" + name + "' is in a parent cycle: "
                        + String.join(" -> ", walked) + " -> " + current
                        + ". A kind inherits its parent's table, so a cycle has no first kind to "
                        + "resolve and no sprout would carry a table at all.");
            }
            SproutDefinition definition = types.get(current);
            if (definition == null) {
                throw new IllegalStateException("Sprout type '" + name + "' inherits from '" + current
                        + "', which this configuration does not declare. The seven shipped kinds "
                        + "form a chain from common to emerald plus two roots.");
            }
            String parent = definition.getParent();
            if (parent == null) {
                return depth;
            }
            depth++;
            current = parent;
        }
    }

    /**
     * The monolith's {@code withDefaultDrop}, on real classes.
     *
     * <p>Appends {@code defaults} to every field's rows, skipping names the field already lists. The
     * monolith's version returned the JSON unchanged when there were no defaults and would have
     * thrown a bare {@code NullPointerException} on a field that declared no {@code itemDrop};
     * neither case exists in the shipped YAML and both are handled, because "no defaults" is three
     * of the seven kinds and a field without rows is an obvious thing to add.
     *
     * <p><b>Called on BOTH sides of a merge, and it MUTATES rather than returning a copy.</b> That
     * is not an implementation shortcut, it is the monolith's mechanism and both of its halves are
     * load-bearing: {@code mergeJson} read {@code withDefaultDrop(parent)} and
     * {@code withDefaultDrop(child)}, and because it mutated its argument in place, the parent's
     * top-level rows were folded into the parent's <em>own stored table</em> as well as into every
     * child. Omitting the parent call would quietly drop three rows from five of the seven tables;
     * copying the parent's lists instead would drop the same three rows from the root's own payout.
     * See the class comment for the exact list of kinds that loses which rows.
     *
     * <p>It is idempotent, because {@link #appendMissing} dedups by name — which is what lets a
     * grandchild re-apply it to a parent that has already been enriched and get the same answer the
     * monolith's shared mutable JSON gave, and what makes the order of two siblings irrelevant.
     */
    private static Map<String, List<SproutDrop>> withDefaultDrop(Map<String, List<SproutDrop>> fields,
                                                                  List<SproutDrop> defaults) {
        if (defaults == null || defaults.isEmpty()) {
            return fields;
        }
        for (Map.Entry<String, List<SproutDrop>> field : fields.entrySet()) {
            appendMissing(field.getValue(), defaults);
        }
        return fields;
    }

    /**
     * The monolith's {@code mergeJson}: for each field the parent has, either merge the parent's
     * rows into the child's field of the same name, or append the parent's whole field entry.
     *
     * <p>Order within a field is child's rows first, then the parent's extras; order across fields
     * is the child's own declaration order with the parent's missing fields appended. Both are the
     * monolith's append order and {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService}
     * rolls rows in list order, so it decides the order items appear in a reward screen.
     */
    private static Map<String, List<SproutDrop>> merge(Map<String, List<SproutDrop>> parent,
                                                       Map<String, List<SproutDrop>> child) {
        for (Map.Entry<String, List<SproutDrop>> inherited : parent.entrySet()) {
            List<SproutDrop> own = child.get(inherited.getKey());
            if (own == null) {
                child.put(inherited.getKey(), inherited.getValue());
            } else {
                appendMissing(own, inherited.getValue());
            }
        }
        return child;
    }

    /**
     * Appends every entry of {@code extras} whose name {@code target} does not already contain.
     *
     * <p>The monolith's {@code mergeDrop}, and its dedup is by <b>name only</b>: a parent's
     * {@code ticket 1-2} does not join a child's {@code ticket 1-4}, the child's wins outright. That
     * is how {@code legendarysprout}'s {@code star-jelly 1-2} beats the {@code 1-1} it inherits
     * twice, and it is preserved rather than merged per row.
     */
    private static void appendMissing(List<SproutDrop> target, Collection<SproutDrop> extras) {
        Set<String> present = new LinkedHashSet<>();
        for (SproutDrop drop : target) {
            present.add(drop.getName());
        }
        for (SproutDrop drop : extras) {
            if (present.add(drop.getName())) {
                target.add(drop);
            }
        }
    }

    /** Fresh, mutable copies — nothing resolved here aliases the bound config's own lists. */
    private static Map<String, List<SproutDrop>> copyFields(List<SproutFieldDrop> fields) {
        Map<String, List<SproutDrop>> copied = new LinkedHashMap<>();
        if (fields == null) {
            return copied;
        }
        for (SproutFieldDrop field : fields) {
            copied.put(field.getName(), new ArrayList<>(
                    field.getItemDrop() == null ? List.of() : field.getItemDrop()));
        }
        return copied;
    }

    /**
     * Every resolved table, by kind then field name.
     *
     * <p>Unmodifiable at both levels, frozen by {@link #resolve}, so a caller that walks them
     * cannot reach back into the config.
     */
    public Map<String, Map<String, List<SproutDrop>>> byKind() {
        return this.tables;
    }

    /** Whether this config declares a kind under this name. */
    public boolean has(String sproutName) {
        return this.tables.containsKey(sproutName);
    }

    /**
     * The rows one kind pays on one field, or an empty list.
     *
     * <p><b>An empty list is a real answer and not a lookup failure.</b> {@code ant} is the field
     * no table names, and a sprout on it would pay nothing — which is why neither producer can put
     * one there. A kind that does not exist also answers empty rather than throwing, because the
     * name reaches this method from an admin path this slice did not port and from
     * {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService}'s own draw, and a
     * {@code /sim reload} that deletes a kind must not be able to take the sweep down.
     *
     * <p>The monolith, on a kind with no row for the field, did
     * {@code sproutsJson.get(...).getAsJsonObject("reward").get(fieldName)} — a null — and handed
     * that to {@code GlobalSerializers.fromJson}, which threw. So a field with no rows was a crash
     * there and is an empty payout here.
     */
    public List<SproutDrop> tableFor(String sproutName, String fieldName) {
        Map<String, List<SproutDrop>> fields = this.tables.get(sproutName);
        if (fields == null) {
            return List.of();
        }
        return fields.getOrDefault(fieldName, List.of());
    }

    /** The kinds this table set knows, in config declaration order. */
    public Set<String> names() {
        return Collections.unmodifiableSet(this.tables.keySet());
    }

    @Override
    public String toString() {
        return "SproutTables[" + String.join(", ", this.tables.keySet()) + "]";
    }

}
