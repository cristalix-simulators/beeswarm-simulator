package dev.matswuuu.simulator.beeswarm.dice;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Tells the client to sprinkle glitter over the fields a dice boosted for
 * {@link #getDurationMillis() durationMillis}, starting when the payload arrives. It is known by
 * {@link #getName() name}: a new payload with the same name replaces all the fields being drawn, so
 * a new roll moves the sparkles to the new fields. A payload with no duration removes them.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DicePayload {

    public static final String CHANNEL = "bss:dice";

    /**
     * The name of the dice buff, see {@link Dice#BUFF_NAME}.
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
