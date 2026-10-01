package dev.matswuuu.simulator.beeswarm.item.modifier;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * How rare a modifier is, and how far it can be upgraded: the monolith's
 * {@code dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity}, all five constants and all five
 * {@code maxLevel}s verbatim.
 *
 * <p>The {@code int maxLevel} is the whole reason this enum exists on the server rather than being a
 * string. {@code ItemModifier.getMaxLevel()} returned {@code rarity.getMaxLevel()} and
 * {@code ItemModifierService.upgradeModifier} opened with
 * {@code if (itemModifier.getLevel() >= itemModifier.getMaxLevel()) return;}, so the cap is what
 * decides whether an upgrade spends honey at all — and the five numbers are a balance table, not a
 * derivation. {@link BssModifierService#upgrade} is where the cap is enforced.
 *
 * <h2>Ordinal is load-bearing twice over</h2>
 *
 * <ol>
 *   <li><b>The upgrade cap is per-rarity</b> and this is the only place it lives, so
 *       {@link #getMaxLevel()} is the single answer to "how far can this go".</li>
 *   <li><b>The generated catalogue multiplies a colour's stat ranges by {@code 1 + i} where
 *       {@code i} is the ordinal</b> — the monolith's {@code ItemModifierConfiguration.init()} wrote
 *       {@code var multiplier = 1 + rarityMultiplier * i} over {@code ModifierRarity.values()}, so a
 *       legendary red modifier rolls 4&times; the numbers a common one rolls and an epic one rolls
 *       3&times;. {@link BssModifierConfig} reproduces that with {@link #ordinal()}, which means the
 *       <b>declaration order of these five constants is a balance number</b> and reordering them
 *       would silently retune 320 definitions.</li>
 * </ol>
 *
 * <p>The same ordinal also decides which rarities carry the colour's passives: the monolith wrote
 * {@code if (i >= ModifierRarity.EPIC.ordinal())}, so EPIC and LEGENDARY do and the three below do
 * not. That is a threshold, not a property of any one constant, and it is why this is not a
 * {@code boolean} field — see {@link BssModifierConfig}.
 *
 * <h2>The names are a persisted wire format, twice over</h2>
 *
 * <p>{@code modifier.yml}'s {@code upgradeItems}, {@code upgradeHoney} and {@code changeReward} are
 * {@code Map<ModifierRarity, …>} and {@code lootbox.yml}'s rarity table is the same shape, so Jackson
 * resolves {@code COMMON:} by constant name and a rename is a config bind failure at
 * {@code reload()} — a boot failure, which is the good failure. And
 * {@link BssStatItemModifierDocument#getRarity()} writes the name into every stored player's
 * document, so a rename is also a data migration. Renaming one of these is neither a refactor nor a
 * typo fix.
 *
 * <p><b>There is no {@code ItemCategory.MODIFIER} here.</b> The monolith's
 * {@code ItemModifier.getCategory()} and {@code ModifierLootboxItem.getCategory()} both returned
 * {@code ItemCategory.MODIFIER}, a classification the item screens grouped by. The platform's
 * grouping is {@code SimulatorPlayerInventory.getSection}, a two-entry switch on {@code "aura"} and
 * {@code "pet"} with {@code OTHER} as the default, so both families land in {@code OTHER} with the
 * tools and the treats and adding a section would mean editing simulator-core for a cosmetic win.
 * See {@link BssStatItemModifier#TYPE} and {@link dev.matswuuu.simulator.beeswarm.item.lootbox.BssModifierLootbox#TYPE}.
 *
 * <p>The monolith's {@code getLocalizedName()} was {@code String.format(I18NPattern.MODIFIER_RARITY,
 * name())} — a bare uppercased constant name — and this project has no i18n layer, so there is no
 * localised name here at all rather than an English approximation of one. A text pass owns it.
 */
@Getter
@RequiredArgsConstructor
public enum ModifierRarity {

    /** Cap 8, and ordinal 0, so {@code 1 + rarityMultiplier * 0} — the unscaled numbers. */
    COMMON(8),

    /** Cap 30, ordinal 1, so {@code 1 + rarityMultiplier} — the monolith's declared multiplier of 1. */
    UNCOMMON(30),

    /** Cap 60, ordinal 2, so {@code 1 + 2 * rarityMultiplier}. */
    RARE(60),

    /**
     * Cap 120, ordinal 3. The first constant that carries a colour's passives, because the monolith
     * gated them on {@code i >= ModifierRarity.EPIC.ordinal()}.
     */
    EPIC(120),

    /** Cap 250, ordinal 4, so {@code 1 + 4 * rarityMultiplier} — four times a common modifier's roll. */
    LEGENDARY(250);

    /**
     * How many upgrades this rarity's modifiers can take, and the monolith's number for each of the
     * five. Not derived from anything: the caps grow faster than the rarity ladder (8, 30, 60, 120,
     * 250) while the roll multiplier grows linearly in the ordinal, so a legendary modifier is
     * 4&times; as strong as a common one and can be upgraded 31&times; as far.
     */
    private final int maxLevel;

    /**
     * The monolith's {@code i >= ModifierRarity.EPIC.ordinal()} threshold, as a method.
     *
     * <p>Stated rather than left as an ordinal comparison at the one call site that needs it, because
     * {@code ordinal()} reads as "position in an enum declaration" and this reads as what it is: the
     * rarities whose modifiers carry their colour's passive abilities. Adding a sixth constant above
     * {@link #EPIC} inherits the behaviour without anyone deciding it, which is the same
     * accidental-inheritance the {@code EquipmentSlot.isArmor()} switch was written to refuse — but
     * here the monolith's rule really was positional, so it is reproduced positionally and said so.
     */
    public boolean carriesColourPassives() {
        return ordinal() >= EPIC.ordinal();
    }

}
