package dev.matswuuu.simulator.beeswarm.item.lootbox;

/**
 * The five tiers of modifier crate: the monolith's {@code modifier-lootbox.yml}'s {@code probability}
 * keys, {@code common}, {@code uncommon}, {@code rare}, {@code epic} and {@code legendary}.
 *
 * <p><b>This is not {@link dev.matswuuu.simulator.beeswarm.item.modifier.ModifierRarity}, and the two
 * are deliberately separate enums.</b> The names overlap almost completely and they are different
 * facts:
 *
 * <ul>
 *   <li>{@code ModifierRarity} is a property of a <b>modifier</b>. It sets the modifier's upgrade cap
 *       ({@code 8, 30, 60, 120, 250}) and its ordinal sets how much bigger its rolled stats are.</li>
 *   <li>{@code ModifierLootboxRarity} is a property of a <b>crate</b>. It selects which modifier
 *       rarities the crate can roll and in what proportion, and the answer is not a subset ordering:
 *       the monolith's {@code common} crate rolls {@code {COMMON: 0.8, UNCOMMON: 0.8}} — so a
 *       <em>common</em> crate can hand out an <em>uncommon</em> modifier at a 50/50 split, and
 *       {@code uncommon} rolls {@code {UNCOMMON: 0.85, RARE: 0.15}}. The distribution is a per-crate
 *       table and nothing about it follows from the modifier caps.</li>
 * </ul>
 *
 * <p>Collapsing them would have been shorter and wrong twice over: the upgrade caps would have had
 * to become a lookup keyed on something that is not the modifier, and {@link #COMMON} would have
 * gained a {@code maxLevel} it has no meaning for. The monolith kept them apart too — its crate
 * carried a {@code ModifierRarity modifierRarity} whose <em>values</em> came from the crate table's
 * outer keys, which are these five strings.
 *
 * <h2>The names are a persisted wire format</h2>
 *
 * <p>{@code BssModifierLootboxConfig.probability} is a {@code Map<ModifierLootboxRarity, …>} so
 * Jackson resolves {@code common:} by constant name and an unknown one is a bind failure at
 * {@code reload()} — a boot failure, which is the good failure. And
 * {@link dev.matswuuu.simulator.beeswarm.item.lootbox.persistent.BssModifierLootboxDocument#getRarity()}
 * writes the name into every stored player's document, so a rename is a data migration.
 *
 * <p>And one more place: the crate's <em>name</em> is
 * {@code <colour>-modifier-<tier>-lootbox} — {@link dev.matswuuu.simulator.beeswarm.item.lootbox.config.BssModifierLootboxConfig#crateName}
 * builds it — so this enum's name is part of forty item names and of every shop product and reward
 * that names one.
 */
public enum ModifierLootboxRarity {

    /** Rolls a COMMON modifier 80% of the time and an UNCOMMON one 80% of the time. */
    COMMON,

    /** Rolls UNCOMMON at 0.85 and RARE at 0.15. */
    UNCOMMON,

    /** Rolls RARE at 0.9 and EPIC at 0.1. */
    RARE,

    /** Rolls EPIC at 0.95 and LEGENDARY at 0.05. */
    EPIC,

    /** Rolls LEGENDARY, always. The only crate with a single-entry table. */
    LEGENDARY

}