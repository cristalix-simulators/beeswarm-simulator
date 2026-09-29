package dev.matswuuu.simulator.beeswarm.field;

/**
 * The temporary effects a flower block can carry, verbatim from the monolith's
 * {@code dev.matswuuu.beeswarm.field.flower.FlowerStateKey}.
 *
 * <p>The three keys exist here and the three {@code FlowerStateData} subclasses that populate them
 * do not: GOO is the goo's field effect, WET the sprinkler's and ICE the freeze, and each of those
 * is a later wave's item or ability. Only the key set and {@link FlowerBlock#containsState} are
 * Wave 1, because {@code PollenManager} reads {@code GOO} when it converts pollen to honey.
 *
 * <p>Do not add a key here without the data class that writes it — a key nothing can ever put in
 * the map is a constant that reads as a feature and is not one.
 */
public enum FlowerStateKey {

    GOO,
    WET,
    ICE

}
