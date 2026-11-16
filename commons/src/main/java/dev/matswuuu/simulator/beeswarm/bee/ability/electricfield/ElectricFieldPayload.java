package dev.matswuuu.simulator.beeswarm.bee.ability.electricfield;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tells the client to draw its own electric field around the player for
 * {@link #getDurationMillis() durationMillis}, starting when the payload arrives. The field follows
 * the player on the client, as it does on the server. A new payload replaces the field being drawn and
 * restarts its time, so the server sends one on every collect.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ElectricFieldPayload {

    public static final String CHANNEL = "bss:elec-field";

    /**
     * The radius of the field, in blocks.
     */
    @SerializedName("radius")
    private double radius;
    /**
     * How long the field lives, in milliseconds.
     */
    @SerializedName("durationMillis")
    private long durationMillis;

}
