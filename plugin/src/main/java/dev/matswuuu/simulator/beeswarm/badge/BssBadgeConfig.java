package dev.matswuuu.simulator.beeswarm.badge;

import dev.matswuuu.simulator.stat.Stat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The registered {@code simulator.beeswarm.badge} config: all twenty-three of the monolith's badges,
 * in declaration order. The fifth game prefix this project registers, and the first one that is not
 * an item catalogue.
 *
 * <h2>A badge is not a {@code GameObject}, so this does not implement {@code GameObjectConfig}</h2>
 *
 * <p>Every other game prefix is a {@code GameObjectConfig} handed to
 * {@code gameObjectService.registerConfig}, which gives it a name index, a factory and a persisted
 * {@code GameObjectDocument} for free. A badge has none of those: nothing grants one, nothing buys
 * one, it is not in an inventory, and its progress is a per-player number rather than an instance.
 * The monolith held it as {@code Map<String, BadgeData> badges} on {@code User} for the same
 * reason. So this bean is a plain config, the catalogue is indexed by
 * {@link #getBadgesByName()} the way {@code FieldConfig} indexes its fields, and nothing in the
 * composition root registers a factory for it.
 *
 * <h2>{@link #validate()} exists because the two per-rank lists are indexed by rank, off by one
 * against each other</h2>
 *
 * <p>That is the sharpest edge in the subsystem and it is not checkable by the compiler. A badge's
 * {@code requirementValues} is indexed by the rank being <em>left</em> and its {@code buffs} by the
 * rank being <em>held</em>, so the two shift by one against each other and both have
 * {@link BssBadgeRank#PROMOTIONS} entries. Six entries, five entries, eight buffs — every one of
 * those binds, validates and grants a neighbouring rank's bonus, silently, forever. The monolith
 * had the same shape and no check; the two independent code paths that read it agreed, which is
 * what this method checks rather than re-derives.
 */
@Data
public class BssBadgeConfig {

    @NotEmpty
    private List<@Valid @NotNull BssBadgeDefinition> badges = Collections.emptyList();

    /**
     * The badges by name, in declaration order. A method rather than a second property, for
     * {@code BssItemConfig#getToolsByName()}'s reason: a getter that reshaped {@link #badges} would
     * make {@code badge.yml}'s array bind into something the bean never stored.
     *
     * @throws IllegalStateException if two badges share a name, which would silently drop one
     */
    public Map<String, BssBadgeDefinition> getBadgesByName() {
        Map<String, BssBadgeDefinition> byName = new LinkedHashMap<>();
        for (BssBadgeDefinition badge : badges) {
            if (byName.put(badge.getName(), badge) != null) {
                throw new IllegalStateException("Two badges in simulator.beeswarm.badge are named '"
                        + badge.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

    /**
     * Every structural invariant the per-rank indexing depends on, in one place.
     *
     * <p>Called from {@link BssBadgeService}'s constructor, which runs in
     * {@code BeeSwarmSimulatorModule.registerBeans()} — so a file that breaks one of these stops the
     * server at boot with a message naming the badge, instead of granting the wrong number forever.
     * That is the difference between a config defect and a balance bug, and it is the same argument
     * {@code BssAmuletConfig.getDefinitions()} makes for the amulet's roll inputs.
     *
     * @throws IllegalStateException naming the badge and what is wrong with it
     */
    public void validate() {
        // Named once, and defensively: an earlier revision of this message read
        // BssBadgeRank.values()[promotions], which throws ArrayIndexOutOfBoundsException the moment
        // PROMOTIONS and the enum disagree - so the one thing this method exists to report became
        // the thing that failed first. A mutation run caught it by setting PROMOTIONS to
        // values().length. The top rank is the LAST one whatever PROMOTIONS says.
        String topRank = BssBadgeRank.values()[BssBadgeRank.values().length - 1].name();
        for (BssBadgeDefinition badge : badges) {
            String name = badge.getName();
            int promotions = BssBadgeRank.PROMOTIONS;

            if (badge.getRequirementValues().size() != promotions) {
                throw new IllegalStateException("Badge '" + name + "' in simulator.beeswarm.badge "
                        + "declares " + badge.getRequirementValues().size() + " requirementValues. "
                        + "There are " + (BssBadgeRank.values().length) + " ranks, and the list is "
                        + "indexed by the rank being LEFT, so it must hold exactly " + promotions
                        + " entries - one per promotion, and none for " + topRank
                        + ", which is where a badge stops.");
            }
            if (badge.getBuffs().size() != promotions) {
                throw new IllegalStateException("Badge '" + name + "' in simulator.beeswarm.badge "
                        + "declares " + badge.getBuffs().size() + " buffs. The list is indexed by the "
                        + "rank being HELD, so it must hold exactly " + promotions + " entries - one "
                        + "per rank above " + BssBadgeRank.JUNIOR + ", which holds none.");
            }

            // One stat per badge, at seven sizes. Two names would be a bonus the monolith never had.
            String buffName = badge.getBuffs().get(0).getName();
            if (buffName == null || buffName.isBlank()) {
                throw new IllegalStateException("Badge '" + name + "' in simulator.beeswarm.badge has "
                        + "a bonus with no stat name. It would build a Stat nobody can read: "
                        + "Stat.canMerge calls other.getName().equalsIgnoreCase(...), so getStatValue "
                        + "throws NullPointerException on whichever player reached the rank first.");
            }
            for (Stat buff : badge.getBuffs()) {
                if (buff.getName() == null || !buff.getName().equals(buffName)) {
                    throw new IllegalStateException("Badge '" + name + "' in simulator.beeswarm.badge "
                            + "grants '" + buff.getName() + "' as well as '" + buffName + "'. A badge "
                            + "grants ONE stat at " + promotions + " sizes; a second name is a bonus "
                            + "the monolith's single `buff:` field could not express, and no menu would "
                            + "know to show it.");
                }
            }

            // Monotone thresholds, because progress is consumed per rank rather than accumulated.
            // A decreasing one would make a later rank easier than an earlier one, which is almost
            // certainly a transcription slip rather than a design.
            double previous = Double.NEGATIVE_INFINITY;
            for (Double value : badge.getRequirementValues()) {
                if (value <= previous) {
                    throw new IllegalStateException("Badge '" + name + "' in simulator.beeswarm.badge "
                            + "has a non-increasing requirementValues: " + badge.getRequirementValues()
                            + ". Progress is consumed by a promotion rather than accumulated (see "
                            + "BssBadgeRank.next()), so each rank's requirement is a fresh amount and "
                            + "they increase in the monolith's file for all twenty-three badges.");
                }
                previous = value;
            }
        }
    }

}
