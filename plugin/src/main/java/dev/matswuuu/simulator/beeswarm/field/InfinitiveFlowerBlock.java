package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;

/**
 * A flower in an {@link FieldColor#INFINITIVE} field: collection never takes from it.
 *
 * <p>Verbatim from the monolith's {@code InfinitiveFlowerBlock}, which overrode
 * {@code decrease(int)} to do nothing. {@link #hasFlower()} is inherited and therefore
 * value-based, so a block that has never regrown still reports no flower until its first step —
 * the monolith's override left the block physically present, which is the same answer once the
 * block has regrown.
 *
 * <p><b>It is not exempt from {@link FlowerBlock#MAX_VALUE}.</b> "Infinite" describes what
 * collection does to the block, not how much pollen the block may hold; a regrowth step with no
 * ceiling is precisely the economy bug {@link FlowerBlock#MAX_VALUE} exists to prevent.
 */
public class InfinitiveFlowerBlock extends FlowerBlock {

    public InfinitiveFlowerBlock(String field, FieldPosition position, PollenColor color, double value) {
        super(field, position, color, value);
    }

    /**
     * Takes nothing. The monolith's {@code decrease(int layers)} override, unchanged in effect.
     *
     * <p>Every caller treats the return as a spend: {@code PollenManager} still awards the pollen
     * and still refuses to overfill the player's capacity, it just does not come out of this
     * block.
     */
    @Override
    public void decrease(double amount) {
    }

}
