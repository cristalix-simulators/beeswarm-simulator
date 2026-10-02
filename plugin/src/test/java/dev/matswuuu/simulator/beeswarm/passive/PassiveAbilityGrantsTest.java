package dev.matswuuu.simulator.beeswarm.passive;

import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.modifier.AttachedItemModifiers;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier;
import dev.matswuuu.simulator.beeswarm.item.modifier.StatItemModifierFactory;
import dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig;
import dev.matswuuu.simulator.beeswarm.item.modifier.ModifierRarity;
import dev.matswuuu.simulator.beeswarm.item.modifier.StatItemModifierDefinition;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The rule that decides which of a player's six passives are switched on: six of one item's seven
 * modifier slots must name the same one.
 *
 * <p>Every assertion here is about the <b>count</b> and the <b>host</b>, and the two tests that matter
 * most are {@link #fiveOnAHatAndOneOnANetGrantsNothing} and
 * {@link #theCountIsPerEquippedItemNotPerPlayer}. They are the same rule seen from two sides, and a
 * port that aggregated the counts across a player's whole inventory would pass the first and fail the
 * second — which is the whole difference between reproducing the monolith's
 * {@code EquipableItem.getPassiveAbilities()} and inventing a weaker one that reads as stronger.
 *
 * <p>No rolling and no service: see {@link PassiveFixtures#equip} for why the modifiers are built by
 * hand and what that buys.
 */
class PassiveAbilityGrantsTest {

    private BeeSwarmPlayer player;

    @BeforeEach
    void wire() {
        this.player = PassiveFixtures.player();
    }

    @Test
    void theThresholdIsSixAndNotFiveAndNotSeven() {
        assertEquals(6, PassiveAbilityGrants.PASSIVE_COUNT,
                "EquipableItem.PASSIVE_COUNT = 6 verbatim. It is a threshold against a maximum of "
                        + "seven (AttachedItemModifiers.SLOTS), so a passive is reachable but demands "
                        + "six of seven slots - an extreme balance requirement that is reproduced "
                        + "rather than softened.");
    }

    @Test
    void aBarePlayerHasNothing() {
        assertFalse(this.player.hasPassiveAbility(PassiveAbility.FROST_WALK));
        assertEquals(Set.of(), this.player.getPassiveAbilities());
        assertNull(this.player.getPassiveAbility(PassiveAbility.FROST_WALK),
                "and the monolith's FlowerSoulService.addSoul opened with `if (soulAbility == null) "
                        + "return;`, so null has to be the absent answer");
    }

    @Test
    void sixOnOneItemGrantsItAndFiveDoesNot() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "frost-hat", 5, PassiveAbility.FROST_WALK);
        assertFalse(this.player.hasPassiveAbility(PassiveAbility.FROST_WALK),
                "five of seven is one short, and the fifth modifier is not a rounded-down grant");
        // And getPassiveAbilities() agrees, which is a SEPARATE threshold in a SEPARATE method and was
        // untested: a mutation run changed active()'s `>= PASSIVE_COUNT` to `>= 1` and nothing failed,
        // because every other assertion in this class read hasPassiveAbility. Two rules, two pins.
        assertEquals(Set.of(), this.player.getPassiveAbilities(),
                "the SET honours the same threshold. active() is not hasPassiveAbility() - it is a "
                        + "second loop with its own comparison, and a mutation that lowered only that "
                        + "one survived the first run of this harness.");

        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "frost-hat", 6, PassiveAbility.FROST_WALK);
        assertTrue(this.player.hasPassiveAbility(PassiveAbility.FROST_WALK));
        assertEquals(EnumSet.of(PassiveAbility.FROST_WALK), this.player.getPassiveAbilities());
    }

    @Test
    void fiveOnAHatAndOneOnANetGrantsNothing() {
        // THE load-bearing assertion of this class. The monolith counted across ONE item's modifiers
        // and thresholded that count, so six across two items was never a grant. Aggregating first
        // would hand out a passive the monolith never did.
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", 5, PassiveAbility.FROST_WALK);
        PassiveFixtures.equip(this.player, EquipmentSlot.TOOL, "net", 1, PassiveAbility.FROST_WALK);

        assertFalse(this.player.hasPassiveAbility(PassiveAbility.FROST_WALK),
                "six modifiers naming FROST_WALK, split five-and-one across two equipped items. The "
                        + "monolith's EquipableItem.getPassiveAbilities() counted within one item, so "
                        + "this is not a grant - and a per-player count would have said it was.");
    }

    @Test
    void theCountIsPerEquippedItemNotPerPlayer() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", 5, PassiveAbility.FROST_WALK);
        PassiveFixtures.equip(this.player, EquipmentSlot.TOOL, "net", 1, PassiveAbility.FROST_WALK);

        assertEquals(Map.of(
                        EquipmentSlot.HAT, Map.of(PassiveAbility.FROST_WALK, 5),
                        EquipmentSlot.TOOL, Map.of(PassiveAbility.FROST_WALK, 1)),
                countsBySlot(),
                "the raw numbers behind the previous test, so it fails on the count rather than on a "
                        + "derived boolean. This is what EquipableItem.getAllPassiveAbilities() "
                        + "produced, once per item.");
    }

    @Test
    void twoItemsAtSixGrantItOnce() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", 6, PassiveAbility.FROST_WALK);
        PassiveFixtures.equip(this.player, EquipmentSlot.TOOL, "net", 6, PassiveAbility.FROST_WALK);

        Set<PassiveAbility> active = this.player.getPassiveAbilities();
        assertTrue(active.contains(PassiveAbility.FROST_WALK));
        assertEquals(1, active.size(), "a Set, and the union of two thresholded sets. The monolith's "
                + "passiveAbilities map was keyed by passive, so two sources were also one entry there "
                + "- but its unequip path removed on the first item that stopped granting it, which is "
                + "the refcount bug PassiveAbilityGrants' class comment says a derived set cannot "
                + "reproduce.");
    }

    @Test
    void oneModifierNamingTwoPassivesCountsTowardBoth() {
        // The monolith's getAllPassiveAbilities() merged each passive separately over the same
        // modifier list, so a single modifier naming two counted once for each. Built here by hand
        // rather than through PassiveFixtures.equip because that helper places one passive per
        // modifier and this is the only case where the two halves disagree.
        AttachedItemModifiers attached = new AttachedItemModifiers();
        attached.setItemName("hat");
        for (int slot = 0; slot < PassiveAbilityGrants.PASSIVE_COUNT; slot++) {
            var modifier = PassiveFixtures.modifier(PassiveAbility.FROST_WALK,
                    PassiveAbility.GOO_FOOTSTEP);
            PassiveFixtures.hold(this.player, modifier);
            attached.getSlots().put(slot, modifier.getId());
        }
        this.player.getInventory().getEquipment().put(EquipmentSlot.HAT, "hat");
        this.player.getInventory().getItemModifiers().put(EquipmentSlot.HAT, attached);

        assertEquals(Map.of(PassiveAbility.FROST_WALK, 6, PassiveAbility.GOO_FOOTSTEP, 6),
                this.player.getInventory().getEquippedModifierPassiveCounts(EquipmentSlot.HAT),
                "six modifiers, each naming both, so both counts reach the threshold");
        assertTrue(this.player.hasPassiveAbility(PassiveAbility.FROST_WALK));
        assertTrue(this.player.hasPassiveAbility(PassiveAbility.GOO_FOOTSTEP));
        assertEquals(2, this.player.getPassiveAbilities().size());
    }

    @Test
    void aModifierWhoseHostIsNoLongerInTheSlotGrantsNothing() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "frost-hat", 6,
                PassiveAbility.FROST_WALK);
        assertTrue(this.player.hasPassiveAbility(PassiveAbility.FROST_WALK));

        PassiveFixtures.swapEquippedItem(this.player, EquipmentSlot.HAT, "plain-hat");

        assertFalse(this.player.hasPassiveAbility(PassiveAbility.FROST_WALK),
                "the modifiers are still in the inventory and still socketed into the slot - but the "
                        + "slot holds a different item, and AttachedItemModifiers.itemName is what makes "
                        + "the entry inert rather than wrong. A player who swaps a frost hat for a "
                        + "plain one must not keep the frost walk, and this is the same guard that "
                        + "getEquippedModifierStats() has had since the modifier slice.");
    }

    @Test
    void aModifierThePlayerNoLongerHoldsGrantsNothing() {
        var placed = PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "frost-hat", 6,
                PassiveAbility.FROST_WALK);
        PassiveFixtures.release(this.player, placed.getLast());

        assertEquals(Map.of(PassiveAbility.FROST_WALK, 5),
                this.player.getInventory().getEquippedModifierPassiveCounts(EquipmentSlot.HAT),
                "five now resolve, and the sixth id resolves to nothing - which contributes nothing "
                        + "rather than throwing. The same degradation getEquippedModifierStats() "
                        + "documents for an id that resolves to nothing, and the reason this is worth "
                        + "a test is that a throw here would be thrown out of the walking sweep.");
    }

    @Test
    void theCountsAreKeyedBySlotAndEmptyForASlotWithNothing() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", 6, PassiveAbility.FROST_WALK);

        assertEquals(Map.of(), this.player.getInventory().getEquippedModifierPassiveCounts(EquipmentSlot.TOOL),
                "an empty slot has no modifiers to count");
        assertEquals(Map.of(),
                this.player.getInventory().getEquippedModifierPassiveCounts(EquipmentSlot.SPRINKLER),
                "and so does a slot that was never equipped at all");
    }

    @Test
    void aRolledModifierCarriesItsDefinitionsPassivesAndNotADefaultedSet() {
        // The roll path, which is the only way a modifier reaches a player's inventory in
        // production. StatItemModifierFactory.normalize copies the definition's ids onto the instance
        // (the rarity and the passives ARE overwritten on every login, because both are config),
        // and this is the assertion that the Set retype survived that copy - a defaulted Set.of() on
        // the instance would make the whole subsystem inert while every definition test still passed.
        var service = new dev.matswuuu.simulator.game.GameObjectService();
        service.registerConfig(BssTestConfigs.modifierConfig());
        service.registerFactory(new StatItemModifierFactory(BssTestConfigs.statService()));

        String redEpic = BssModifierConfig.definitionName("red", "starshard", ModifierRarity.EPIC);
        BssStatItemModifier rolled = (BssStatItemModifier) service.create(redEpic);
        StatItemModifierDefinition declared = (StatItemModifierDefinition) service.requireDefinition(
                BssModifierConfig.definitionName("red", "starshard", ModifierRarity.EPIC));

        assertEquals(new java.util.LinkedHashSet<>(declared.getPassives()), rolled.getPassives(),
                "red's EPIC definition and the modifier rolled from it agree. Compared as sets on "
                        + "purpose: the definition holds a List because that is what a YAML sequence "
                        + "binds, and the instance holds a Set because a single modifier must not be "
                        + "able to name the same passive twice — so assertEquals on the two types "
                        + "would compare ArrayList to LinkedHashSet and fail for the right reason in "
                        + "the wrong way.");
        assertEquals(List.of(PassiveAbility.GATHERING_FLAME), List.copyOf(rolled.getPassives()));
        assertTrue(rolled.getPassives().contains(PassiveAbility.GATHERING_FLAME),
                "and it is the constant itself, so BeeSwarmPlayerInventory's count is a merge over "
                        + "constants rather than over strings");
    }

    @Test
    void theDataIsAFreshObjectEveryCallAndNeverNullForAnActivePassive() {
        PassiveFixtures.equip(this.player, EquipmentSlot.HAT, "hat", 6, PassiveAbility.FROST_WALK);

        PassiveAbilityData first = this.player.getPassiveAbility(PassiveAbility.FROST_WALK);
        PassiveAbilityData second = this.player.getPassiveAbility(PassiveAbility.FROST_WALK);
        assertNotNull(first);
        assertNotSame(first, second,
                "nothing here stores one - PassiveAbilityData's class comment has the grep "
                        + "establishing that nothing in the MONOLITH wrote one either except the soul "
                        + "service. So this hands out a fresh default every call, which is "
                        + "indistinguishable from the monolith's stored object because it was always "
                        + "three zeros.");

        first.setCount(4);
        assertEquals(0, second.getCount(),
                "and because it is not stored, a caller mutating it cannot be seen by the next reader "
                        + "- which the monolith's stored instance would have allowed, and which is the "
                        + "one behavioural difference stated rather than papered over.");
    }

    @Test
    void nullsAreAnswersRatherThanThrows() {
        assertFalse(PassiveAbilityGrants.hasPassiveAbility(null, PassiveAbility.FROST_WALK));
        assertFalse(PassiveAbilityGrants.hasPassiveAbility(this.player, null));
        assertEquals(Set.of(), PassiveAbilityGrants.active(null));
        assertNull(PassiveAbilityGrants.data(null, PassiveAbility.FROST_WALK));
    }

    // ------------------------------------------------------------------ the shipped catalogue

    @Test
    void everyShippedModifierPassiveIsAConstantAndTheCatalogueIsUnchanged() {
        BssModifierConfig config = BssTestConfigs.modifierConfig().get();

        // The retype, asserted end to end over the whole generated catalogue: 8 colours x 8 gems x 5
        // rarities, each definition's passive list equal to the colour table's entry exactly when the
        // rarity carries colour passives. Before this slice the field was List<String> and a typo
        // bound without complaint; now a typo cannot bind at all, and this is the assertion that the
        // catalogue still does.
        //
        // Built from the config's OWN colours and gems rather than from a hand-written list, so a
        // catalogue that grew or lost an entry fails here rather than being silently unexamined.
        int withPassives = 0;
        for (String color : config.getColors()) {
            List<PassiveAbility> colourPassives = config.getPassives().getOrDefault(color, List.of());
            for (String gem : config.getGems()) {
                for (ModifierRarity rarity : ModifierRarity.values()) {
                    StatItemModifierDefinition definition = generated(config, color, gem, rarity);
                    List<PassiveAbility> expected = rarity.carriesColourPassives()
                            ? colourPassives : List.of();
                    assertEquals(expected, definition.getPassives(),
                            definition.getName() + " is " + rarity + ", which "
                                    + (rarity.carriesColourPassives() ? "carries" : "does not carry")
                                    + " colour passives, and the colour table for '" + color + "' is "
                                    + colourPassives);
                    if (!expected.isEmpty()) {
                        withPassives++;
                    }
                }
            }
        }

        assertEquals(80, withPassives,
                "the monolith's 8 colours of which FIVE declare a passive (red, blue, cyan, brown, "
                        + "white - green, grey and orange do not), times 8 gems, times the 2 rarities "
                        + "that carry them: 5 * 8 * 2 = 80. The 81st is the one hand-declared "
                        + "modifier, start-modifier-common, which startModifierCommonIsTheOneDeclared"
                        + "DefinitionAndItCarriesTheWalkingPassive asserts separately - it is not part "
                        + "of the generated cross product and counting it here would mean finding it "
                        + "by a name pattern it does not have.");
    }

    /** One generated definition, by the name {@link BssModifierConfig} gives it. */
    private static StatItemModifierDefinition generated(BssModifierConfig config,
                                                       String color,
                                                       String gem,
                                                       ModifierRarity rarity) {
        return config.getDefinitions().stream()
                .filter(StatItemModifierDefinition.class::isInstance)
                .map(StatItemModifierDefinition.class::cast)
                .filter(definition -> definition.getName()
                        .equals(BssModifierConfig.definitionName(color, gem, rarity)))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no definition named "
                        + BssModifierConfig.definitionName(color, gem, rarity)));
    }

    @Test
    void theFiveColourPassivesAreTheOnesTheMonolithDeclaredAndNothingElse() {
        var config = BssTestConfigs.modifierConfig().get();

        Set<PassiveAbility> declared = new TreeSet<>(EnumSet.noneOf(PassiveAbility.class));
        for (StatItemModifierDefinition definition : config.getDefinitions().stream()
                .filter(StatItemModifierDefinition.class::isInstance)
                .map(StatItemModifierDefinition.class::cast)
                .toList()) {
            declared.addAll(definition.getPassives());
        }

        assertEquals(Set.of(PassiveAbility.FROST_WALK, PassiveAbility.GATHERING_BUBBLE,
                        PassiveAbility.GATHERING_FLAME, PassiveAbility.GATHERING_WALK,
                        PassiveAbility.GOO_FOOTSTEP),
                declared,
                "stat-modifier.yml's colour table names five ids and its one declared modifier names "
                        + "GATHERING_WALK, and GATHERING_WALK is in both sets. SOUL_ASCENDER is the "
                        + "only constant no modifier grants - it is the soul chain's, and the file "
                        + "declares no source for it.");
    }

    @Test
    void startModifierCommonIsTheOneDeclaredDefinitionAndItCarriesTheWalkingPassive() {
        var config = BssTestConfigs.modifierConfig().get();
        var declared = config.getModifiers().get("start-modifier-common");

        assertNotNull(declared, "stat-modifier.yml's `modifiers:` map holds exactly one entry and "
                + "this is it");
        assertEquals(List.of(PassiveAbility.GATHERING_WALK), declared.getPassives());
        assertEquals(ModifierRarity.COMMON, declared.getRarity(),
                "which is the awkward one: the colour table is EPIC-and-above only, and this is the "
                        + "monolith's single hand-declared modifier carrying a passive at COMMON.");
    }

    // ------------------------------------------------------------------ helpers

    /** The raw per-slot counts, which is what {@link #fiveOnAHatAndOneOnANetGrantsNothing} asserts on. */
    private Map<EquipmentSlot, Map<PassiveAbility, Integer>> countsBySlot() {
        Map<EquipmentSlot, Map<PassiveAbility, Integer>> counts = new LinkedHashMap<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            var slotCounts = this.player.getInventory().getEquippedModifierPassiveCounts(slot);
            if (!slotCounts.isEmpty()) {
                counts.put(slot, slotCounts);
            }
        }
        return counts;
    }

}