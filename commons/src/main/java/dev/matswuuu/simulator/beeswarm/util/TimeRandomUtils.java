package dev.matswuuu.simulator.beeswarm.util;

import lombok.experimental.UtilityClass;
import lombok.val;

import java.util.List;

/**
 * Global 3-second tick bucket, despite the name.
 *
 * <p>Nothing here is random. {@link TimeUtil#_3sec()} returns a value that
 * changes every three seconds, so every bee re-picks its swarm slot on the same
 * boundary; the {@code index} argument offsets the phase per bee so they do not
 * all land on the same cell. The synchronised tick is the point — do not add
 * jitter and do not "fix" the name by making it random.
 *
 * <p>Two preserved monolith behaviours, kept deliberately rather than repaired:
 * the {@code Math.abs} after a Java {@code %} is vestigial for a non-negative
 * index but still guards the negative case {@code _3sec() + index} would
 * otherwise produce, and an empty list throws {@code ArithmeticException} from
 * {@code % 0} rather than a clearer exception.
 */
@UtilityClass
public class TimeRandomUtils {

    public <T> T getElement(List<T> list) {
        val current = TimeUtil._3sec();
        val i = (int) (current % list.size());
        return list.get(Math.abs(i));
    }

    public <T> T getElement(List<T> list, int index) {
        val current = TimeUtil._3sec();
        val i = (int) ((current + index) % list.size());
        return list.get(Math.abs(i));
    }

}
