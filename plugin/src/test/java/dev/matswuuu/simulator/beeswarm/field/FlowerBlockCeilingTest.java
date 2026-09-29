package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every path that writes {@link FlowerBlock#getValue()}, and none of them may leave a flower outside
 * {@code [0, MAX_VALUE]}.
 *
 * <p>Separate from {@link FlowerBlockTest} so that file stays byte-identical to the plan's brief:
 * these are the regression tests for a defect the brief's three tests do not reach.
 *
 * <p><b>What the defect was.</b> {@code increase} and {@code decrease} clamped, and the Lombok
 * {@code @Setter} and the four-argument constructor did not. So {@code setValue(1e9)} produced a
 * flower holding a billion pollen, and {@code setValue(-7)} produced a negative one — and neither
 * {@code hasFlower()} nor the next {@code increase} would have corrected it. The only thing
 * standing between the config and an over-ceiling flower was {@code @Max(2)} on
 * {@code FieldDefinition.value}, which constrains a YAML value and nothing else: the next wave
 * that calls {@code setValue} from a reward or ability handler has no such guard.
 */
class FlowerBlockCeilingTest {

    private static final double EPSILON = 1e-9;

    @Test
    void setValueCannotExceedTheCeiling() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);

        flower.setValue(1e9);

        assertEquals(FlowerBlock.MAX_VALUE, flower.getValue(), EPSILON,
                "the setter wrote value raw, so an over-ceiling amount became an over-ceiling flower");
    }

    @Test
    void setValueCollapsesNaNToZeroRatherThanPassingItThrough() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);

        flower.setValue(Double.NaN);

        assertEquals(0.0, flower.getValue(), EPSILON,
                "Math.min(MAX_VALUE, NaN) is NaN and Math.max(0, NaN) is NaN, so the clamp does not "
                        + "catch it. A NaN bricks the flower: hasFlower() stays false forever and "
                        + "every later increase is NaN + x.");
        flower.increase(5.0);
        assertEquals(5.0, flower.getValue(), EPSILON, "the flower must still be usable afterwards");
    }

    @Test
    void setValueCannotGoNegative() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 10.0);

        flower.setValue(-7);

        assertEquals(0.0, flower.getValue(), EPSILON,
                "a negative value satisfies no predicate in the game and is an amount increase() would "
                        + "have to climb out of");
        assertFalse(flower.hasFlower());
    }

    @Test
    void aStageBeyondTheCeilingProducesAFullFlowerNotAnOverfullOne() {
        // This is the live path today: stagePicker(5) -> valueForStage(5) == 200.0. Only
        // @Max(2) on FieldDefinition.value stands between that and a 200-pollen flower.
        FlowerBlock flower = new FlowerBlock("f", new FieldPosition("w", 0, 64, 0), PollenColor.WHITE,
                FlowerBlock.valueForStage(5));

        assertEquals(200.0, FlowerBlock.valueForStage(5), EPSILON, "the stage helper is unchanged");
        assertEquals(FlowerBlock.MAX_VALUE, flower.getValue(), EPSILON,
                "the constructor assigned value raw, so an impossible stage became an impossible flower");
    }

    @Test
    void constructionClampsBothEnds() {
        assertEquals(FlowerBlock.MAX_VALUE,
                new FlowerBlock("f", new FieldPosition("w", 0, 64, 0), PollenColor.WHITE, 1e9)
                        .getValue(), EPSILON,
                "the constructor assigned value raw");
        assertEquals(0.0,
                new FlowerBlock("f", new FieldPosition("w", 0, 64, 0), PollenColor.WHITE, -7.0)
                        .getValue(), EPSILON,
                "the constructor assigned value raw");
    }

    @Test
    void aValueInsideTheRangeIsUntouched() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 0.0);

        flower.setValue(42.5);

        assertEquals(42.5, flower.getValue(), EPSILON, "clamping is not rounding");
        assertTrue(flower.hasFlower());
    }

    @Test
    void theBoundsThemselvesAreReachable() {
        FlowerBlock flower = FlowerBlock.forTesting(0, 64, 0, 0.0);

        flower.setValue(FlowerBlock.MAX_VALUE);
        assertEquals(FlowerBlock.MAX_VALUE, flower.getValue(), EPSILON);

        flower.setValue(0.0);
        assertEquals(0.0, flower.getValue(), EPSILON);
    }

    @Test
    void anInfinitiveFlowerIsClampedToo() {
        // "Infinite" is about what collection does to the block, not about how much it may hold.
        InfinitiveFlowerBlock flower = new InfinitiveFlowerBlock(
                "f", new FieldPosition("w", 0, 64, 0), PollenColor.RED, 1e9);

        assertEquals(FlowerBlock.MAX_VALUE, flower.getValue(), EPSILON);
        flower.decrease(1e9);
        assertEquals(FlowerBlock.MAX_VALUE, flower.getValue(), EPSILON,
                "decrease is a no-op, and the ceiling still applies to what regrowth can add");
    }

}
