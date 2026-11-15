package dev.matswuuu.simulator.beeswarm.antchallenge;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * The state of the player's ant challenge try, as the client's ant challenge board renders it: a
 * board floating in the world over the challenge's field, showing the round, the points scored, the
 * time left and the pollen the round asks for.
 *
 * <p>Sent when the try starts, whenever its state changes and once more, {@link #active} set to
 * {@code false}, when it ends. {@link #serverTime} is left out of {@code equals}: it changes every
 * send, but it only lets the client turn {@link #endsAt} into its own clock and count the time down
 * by itself.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAntChallengeDataPayload {

    public static final String CHANNEL = "bss:ant-challenge";

    /**
     * Whether the player is taking a try. {@code false} hides the board, and the other fields are
     * then meaningless.
     */
    @SerializedName("active")
    private boolean active;
    /**
     * Where the middle of the board floats: x, y, z.
     */
    @SerializedName("pos")
    private double[] pos;
    /**
     * The server's epoch millis when the payload was built.
     */
    @EqualsAndHashCode.Exclude
    @SerializedName("serverTime")
    private long serverTime;
    /**
     * The server's epoch millis the try ends at, unless the player leaves the field first.
     */
    @SerializedName("endsAt")
    private long endsAt;
    @SerializedName("round")
    private int round;
    @SerializedName("points")
    private int points;
    /**
     * The pollen collected towards {@link #required} this round.
     */
    @SerializedName("collected")
    private BigNumber collected;
    /**
     * The pollen this round asks for.
     */
    @SerializedName("required")
    private BigNumber required;

    public static UpdateAntChallengeDataPayload inactive() {
        return new UpdateAntChallengeDataPayload(false, new double[3], 0, 0, 0, 0, BigNumber.ZERO, BigNumber.ZERO);
    }

}
