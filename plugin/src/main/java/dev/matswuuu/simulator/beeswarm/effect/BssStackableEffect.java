package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.stat.Stat;

/**
 * A {@link BssEffect} with a stack cap and nothing else. The monolith's
 * {@code dev.matswuuu.beeswarm.data.effect.StackableEffect}.
 *
 * <p><b>An interface in the monolith and a class here, and that is the whole of the difference.</b>
 * The monolith's version existed to be <em>implemented alongside</em> something else — it added one
 * method ({@code getMaxAmount()}) to {@code Effect} and
 * {@code Effect.getContainer()} then had to be overridden to build a
 * {@code StackableEffectContainer} instead of a plain one, which is why four classes in that tree
 * each carried a near-identical six-line {@code getContainer()} (and {@code BearMorphAbility} and
 * {@code Mark} carried it *and* a hand-written copy of the copy).
 *
 * <p>Here the cap is a field on {@link BssEffect} ({@link BssEffect#UNBOUNDED} for "no cap") and
 * the container type is a property of the container hierarchy, so "stackable" needs no declaration at
 * all on the effect side. This is the same collapse {@link dev.matswuuu.simulator.beeswarm.item.
 * BssItem} applies to {@code AbstractItem} and {@code BssSpecialKind} applies to five types.
 *
 * <p>What survives of the distinction is the <b>container</b> class, because it is persisted:
 * {@link BssStackableEffectContainer} carries {@link BssEffectContainer#getClassifier()} and nothing
 * else, and the classifier is the one string a stored effect is read back by.
 */
public class BssStackableEffect extends BssEffect {

    @Override
    public BssStackableEffectContainer toContainer() {
        BssStackableEffectContainer container = new BssStackableEffectContainer();
        BssEffectContainer defaults = super.toContainer();
        container.setEffectId(defaults.getEffectId());
        container.setTexture(defaults.getTexture());
        container.setBuffs(defaults.getBuffs());
        container.setDurationMillis(defaults.getDurationMillis());
        container.setRestoringDuration(defaults.isRestoringDuration());
        container.setShouldBeSaved(defaults.isShouldBeSaved());
        container.setTickable(defaults.isTickable());
        container.setMaxAmount(defaults.getMaxAmount());
        return container;
    }

    /**
     * Convenience for a caller that has a stat to hand, in the shape
     * {@code FieldBoostItem.setPercent} used: {@code boost(POLLEN, 0.5)} on a flat stat,
     * {@code boost(CRITICAL_CHANCE, 0.05)} on a percent one.
     *
     * <p>The class is chosen by the <b>caller</b> and not looked up from a stat catalogue, because
     * that is the trap this whole slice exists to avoid: {@link Stat#canMerge} compares
     * {@code getClass()}, so a {@link dev.matswuuu.simulator.stat.PercentStat} offered to a stat
     * {@code simulator.stat} declares {@code flat} is <b>silently dropped</b> — no exception, no log.
     * {@link BssEffectServiceTest#everyBuffANameThisSliceProducesMergesIntoItsDeclaredStat()} is the
     * sweep that keeps a Java-side effect honest, because nothing about {@link Stat#canMerge} is
     * visible in the YAML a reader would check.
     */
    protected void boost(Stat stat) {
        getBuffs().put(stat.getName(), stat);
    }
}