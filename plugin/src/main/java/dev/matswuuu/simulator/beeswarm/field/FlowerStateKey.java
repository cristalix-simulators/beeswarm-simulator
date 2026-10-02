package dev.matswuuu.simulator.beeswarm.field;

/**
 * The temporary effects a flower block can carry, verbatim from the monolith's
 * {@code dev.matswuuu.beeswarm.field.flower.FlowerStateKey}.
 *
 * <p>Two of the three keys now have a data class that writes them: GOO is the goo's field effect
 * and WET is the sprinkler's, {@link dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData}.
 * Only the key set and {@link FlowerBlock#containsState} are Wave 1, because {@code PollenManager}
 * reads {@code GOO} when it converts pollen to honey; WET was added as a producer by the sprinkler
 * slice and is read by {@link FlowerBlock#getNextIncrease()}.
 *
 * <p><b>ICE has no producer here</b> — it is the freeze ability, which is a later slice — so it is
 * a constant that reads as a feature and is not one yet. It was not added in the slice that added
 * WET either, because that is what this class's rule is about: do not add a key without the data
 * class that writes it.
 */
public enum FlowerStateKey {

    GOO,
    WET,
    ICE

}
