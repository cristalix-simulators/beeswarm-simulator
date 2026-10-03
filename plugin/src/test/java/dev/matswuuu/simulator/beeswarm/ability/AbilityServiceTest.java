package dev.matswuuu.simulator.beeswarm.ability;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.ability.beamstorm.BeamStorm;
import dev.matswuuu.simulator.beeswarm.ability.beamstorm.BeamStormConfig;
import dev.matswuuu.simulator.beeswarm.ability.boost.BoostAbility;
import dev.matswuuu.simulator.beeswarm.ability.boost.BoostAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.goo.Glob;
import dev.matswuuu.simulator.beeswarm.ability.goo.GlobConfig;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The ability index and the one selection rule, on hand-built configs.
 *
 * <p>The shipped {@code ability.yml} is exercised by {@link AbilityCatalogueTest}; this class is
 * about the parts no YAML can reach — a duplicate name, a prefix that disagrees with its bean, a
 * slot pointing at an ability that no kind declares. Those are exactly the failures a green
 * {@code ConfigResourcesTest} would not catch.
 */
class AbilityServiceTest {

    private static ConfigSupplier<BeamStormConfig> beamStorms(BeamStorm... entries) {
        BeamStormConfig config = new BeamStormConfig();
        config.setAbilities(List.of(entries));
        return TestAbilitySuppliers.of(config);
    }

    private static BeamStorm beamStorm(String name, AbilityType type) {
        BeamStorm ability = new BeamStorm();
        ability.setName(name);
        ability.setType(type);
        ability.setBaseAmount(25);
        ability.setPerLevel(2);
        return ability;
    }

    private static AbilityService.AbilityKindConfig kind(String kind,
                                                       ConfigSupplier<? extends AbilityConfig> config) {
        return new AbilityService.AbilityKindConfig(kind, config);
    }

    @Test
    void everyAbilityIsIndexedByName() {
        AbilityService service = new AbilityService(List.of(
                kind(BeamStormConfig.KIND, beamStorms(beamStorm("beam-storm", AbilityType.POLLEN)))));

        assertEquals(1, service.kindCount());
        assertEquals(1, service.byName().size());
        AbstractAbility ability = service.byName("beam-storm");
        assertNotNull(ability);
        assertInstanceOf(BeamStorm.class, ability);
        assertEquals("BeamStorm", ability.kind());
    }

    @Test
    void anUnknownNameIsAbsentRatherThanAFailure() {
        AbilityService service = new AbilityService(List.of(
                kind(BeamStormConfig.KIND, beamStorms(beamStorm("beam-storm", AbilityType.POLLEN)))));

        assertNull(service.byName("ice-blast"), "an ability no kind declares is simply not there");
    }

    /**
     * The monolith let whichever file bound last win a duplicated name, which is the silent
     * collision class this repository has been bitten by repeatedly. It is a boot failure here, and
     * <b>in the constructor</b>, so the composition root's bare {@code new AbilityService(...)}
     * statement is what catches it.
     */
    @Test
    void twoKindsMayNotDeclareTheSameAbilityName() {
        GlobConfig goo = new GlobConfig();
        Glob glob = new Glob();
        glob.setName("beam-storm");
        glob.setType(AbilityType.POLLEN);
        glob.setRadius(3);
        goo.setAbilities(List.of(glob));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () ->
                new AbilityService(List.of(
                        kind(BeamStormConfig.KIND, beamStorms(beamStorm("beam-storm", AbilityType.POLLEN))),
                        kind(GlobConfig.KIND, TestAbilitySuppliers.of(goo)))));

        assertTrue(thrown.getMessage().contains("beam-storm"), "names the collision: " + thrown.getMessage());
        assertTrue(thrown.getMessage().contains("BeamStorm") && thrown.getMessage().contains("Glob"),
                "names both kinds, so the reader knows which two files to merge: " + thrown.getMessage());
    }

    /**
     * The prefix and the bean each carry the kind string, and {@code ConfigSupplier} will not give
     * its prefix back — so the two are two literals that have to agree. This is the check that they
     * do, and it is the reason {@code BeeSwarmConfigModule.registerAbility} takes the constant from
     * the bean rather than writing it out again.
     */
    @Test
    void aPrefixThatDisagreesWithItsBeanIsAFailure() {
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () ->
                new AbilityService(List.of(kind("not-the-beams",
                        beamStorms(beamStorm("beam-storm", AbilityType.POLLEN))))));

        assertTrue(thrown.getMessage().contains("not-the-beams"), thrown.getMessage());
        assertTrue(thrown.getMessage().contains(BeamStormConfig.KIND),
                "and names what the bean said: " + thrown.getMessage());
    }

    // --- selection ---

    private static AbilityService withTwoKinds() {
        BoostAbilityConfig boosts = new BoostAbilityConfig();
        BoostAbility haste = new BoostAbility();
        haste.setName("haste");
        haste.setType(AbilityType.POLLEN);
        boosts.setAbilities(List.of(haste));
        return new AbilityService(List.of(
                kind(BeamStormConfig.KIND, beamStorms(beamStorm("beam-storm", AbilityType.POLLEN))),
                kind(BoostAbilityConfig.KIND, TestAbilitySuppliers.of(boosts))));
    }

    @Test
    void onlyTheRequestedTypeAndOtherAreEligible() {
        AbilityService service = withTwoKinds();

        assertEquals("beam-storm", service.select(
                List.of(new AbilitySlot("beam-storm", 1.0, false)), AbilityType.POLLEN, false).getName());
        assertNull(service.select(List.of(new AbilitySlot("haste", 1.0, false)),
                AbilityType.ATTACK, false),
                "a POLLEN ability is not eligible for an attack");
    }

    @Test
    void anOtherAbilityIsEligibleWhateverTheType() {
        BoostAbilityConfig boosts = new BoostAbilityConfig();
        BoostAbility focus = new BoostAbility();
        focus.setName("focus");
        focus.setType(AbilityType.OTHER);
        boosts.setAbilities(List.of(focus));
        AbilityService service = new AbilityService(List.of(
                kind(BoostAbilityConfig.KIND, TestAbilitySuppliers.of(boosts))));

        for (AbilityType type : AbilityType.values()) {
            assertEquals("focus", service.select(
                            List.of(new AbilitySlot("focus", 1.0, false)), type, false).getName(),
                    "OTHER must be eligible as " + type);
        }
    }

    @Test
    void aGiftedOnlyAbilityNeedsAGiftedBee() {
        BoostAbilityConfig boosts = new BoostAbilityConfig();
        BoostAbility inspire = new BoostAbility();
        inspire.setName("inspire");
        inspire.setType(AbilityType.POLLEN);
        boosts.setAbilities(List.of(inspire));
        AbilityService service = new AbilityService(List.of(
                kind(BoostAbilityConfig.KIND, TestAbilitySuppliers.of(boosts))));

        List<AbilitySlot> slots = List.of(new AbilitySlot("inspire", 1.0, true));
        assertNull(service.select(slots, AbilityType.POLLEN, false),
                "beeType.yml marks inspire gifted: true, so an ungifted bee produces nothing");
        assertEquals("inspire", service.select(slots, AbilityType.POLLEN, true).getName());
    }

    /**
     * The monolith's stream started from {@code bee.getAbilities().values()}, so it could only ever
     * see declared abilities. A {@code beeType.yml} entry naming an ability that has since been
     * removed has to degrade to "this bee produces nothing", not take down the tick it was selected
     * from.
     */
    @Test
    void aSlotNamingAnUnknownAbilityIsSkippedRatherThanThrownOn() {
        AbilityService service = withTwoKinds();

        assertNull(service.select(List.of(new AbilitySlot("ability-that-was-removed", 1.0, false)),
                AbilityType.POLLEN, false));
        assertEquals("beam-storm", service.select(
                        List.of(new AbilitySlot("ability-that-was-removed", 1.0, false),
                                new AbilitySlot("beam-storm", 1.0, false)),
                        AbilityType.POLLEN, false).getName(),
                "and it does not displace the ones that are still there");
    }

    @Test
    void nothingToChooseFromIsNullRatherThanAFailure() {
        AbilityService service = withTwoKinds();

        assertNull(service.select(List.of(), AbilityType.POLLEN, false));
        assertNull(service.select(null, AbilityType.POLLEN, false), "a null roster is no roster");
        // Collections.singletonList, not List.of: List.of rejects null elements, so the "hole in the
        // roster" case could not be expressed with it at all.
        assertNull(service.select(java.util.Collections.singletonList(null),
                        AbilityType.POLLEN, false),
                "a hole in the roster is skipped");
    }

    /**
     * {@code ProbabilityMap} skips an entry whose weight is not positive, and {@code beeType.yml}
     * omits {@code probability} for several entries — an omitted {@code double} is {@code 0.0}. So a
     * zero weight has to mean "never", and it has to do that through the map rather than through a
     * filter that would also have to handle a negative.
     */
    @Test
    void aZeroProbabilityMeansNeverAndDoesNotDisturbTheOthers() {
        AbilityService service = withTwoKinds();

        List<AbilitySlot> slots = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            slots.add(new AbilitySlot("beam-storm", 0.0, false));
        }
        assertNull(service.select(slots, AbilityType.POLLEN, false),
                "fifty zero-weight slots still draw nothing");

        slots.add(new AbilitySlot("beam-storm", 1.0, false));
        for (int i = 0; i < 50; i++) {
            assertEquals("beam-storm", service.select(slots, AbilityType.POLLEN, false).getName(),
                    "one positive weight alongside fifty zeroes is still certain");
        }
    }

    /**
     * The draw is <b>weighted</b>, not uniform.
     *
     * <p>Every other selection test here has one positive weight, or one positive weight beside
     * zeroes — and a picker that ignored the weights and dealt among the eligible abilities evenly
     * would pass all of them. So this is the only assertion in the class that can tell a weighted
     * draw from a uniform one, and without it "the weights are honoured" is a claim nothing checks
     * at this level.
     *
     * <p>Weights 1 against 99 put the expected share of the rare ability at 1%. A uniform draw would
     * give it 50%, and the bound is 5%: over 4000 draws the true share sits ~40x below the bound
     * (0.01 against a standard error of 0.0015), so this cannot flake, while a uniform draw misses it
     * by an order of magnitude. Both abilities are {@code POLLEN}, so both are eligible and the
     * filters are not what is being measured.
     */
    @Test
    void theDrawIsWeightedAndNotUniform() {
        AbilityService service = withTwoKinds();
        List<AbilitySlot> slots = List.of(
                new AbilitySlot("beam-storm", 99.0, false),
                new AbilitySlot("haste", 1.0, false));

        int draws = 4_000;
        int haste = 0;
        for (int i = 0; i < draws; i++) {
            if ("haste".equals(service.select(slots, AbilityType.POLLEN, false).getName())) {
                haste++;
            }
        }

        assertTrue(haste < draws * 0.05,
                "a weight-1 ability among a total of 100 is drawn about 1% of the time, not half of "
                        + "it: " + haste + " of " + draws);
        assertTrue(haste > 0, "and it is still reachable, so this is not just a constant");
    }

    @Test
    void theSingleCandidateIsAlwaysTheOneChosen() {
        // The picker draws against the weights and takes the entry whose running total the draw fell
        // under. With one entry there is nothing to get wrong, and this is the assertion that the
        // pair (ability, weight) actually made it into the map that is handed to the picker - a wrong
        // element type there would fail here rather than in game.
        AbilityService service = withTwoKinds();
        AbstractAbility chosen = service.select(
                List.of(new AbilitySlot("beam-storm", 0.01, false)), AbilityType.POLLEN, false);

        assertNotNull(chosen);
        assertSame(service.byName("beam-storm"), chosen);
    }

    @Test
    void byNameIsUnmodifiableAndRebuiltPerCall() {
        AbilityService service = withTwoKinds();

        assertThrows(UnsupportedOperationException.class,
                () -> service.byName().put("injected", beamStorm("injected", AbilityType.POLLEN)));
        // A fresh map per call, not a cached one, because a reload must be visible without
        // rebuilding the service; ConfigSupplier's whole contract is that get() is live.
        assertEquals(2, service.byName().size());
        assertEquals(2, service.byName().size());
    }
}