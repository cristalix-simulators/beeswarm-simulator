package dev.matswuuu.simulator.beeswarm.field;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Tells the client to sprinkle glitter over the fields a boost item boosted for
 * {@link #getDurationMillis() durationMillis}, starting when the payload arrives. A boost is known
 * by {@link #getName() name}: a new payload with the same name replaces all the fields being drawn,
 * so a new use moves the sparkles to the new fields and restarts their time. A payload with no
 * duration or no zones removes them.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FieldBoostPayload {

    public static final String CHANNEL = "bss:field-boost";

    /**
     * The name of the boost's buff.
     */
    @SerializedName("name")
    private String name;
    /**
     * The zones of the boosted fields.
     */
    @SerializedName("zones")
    private List<Zone> zones;
    /**
     * How long the boost lasts, in milliseconds.
     */
    @SerializedName("durationMillis")
    private long durationMillis;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Zone {

        /**
         * The lowest corner of the field zone, {@code [x, y, z]}.
         */
        @SerializedName("min")
        private double[] min;
        /**
         * The highest corner of the field zone, {@code [x, y, z]}.
         */
        @SerializedName("max")
        private double[] max;

    }

}
