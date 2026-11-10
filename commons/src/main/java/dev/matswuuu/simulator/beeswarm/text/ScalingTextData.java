package dev.matswuuu.simulator.beeswarm.text;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A short-lived text the client shows in the world, floating up and scaled by the distance to the
 * camera so it reads the same from anywhere.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScalingTextData {

    /**
     * Where the text appears: x, y, z.
     */
    @SerializedName("pos")
    private double[] pos;
    /**
     * The text, color codes included.
     */
    @SerializedName("text")
    private String text;
    /**
     * Texts that share a tag replace each other: before showing the texts of a message, the client
     * removes every still shown text with a tag found in it. {@code null} for an untagged text that
     * is never removed early.
     */
    @SerializedName("tag")
    private String tag;

}
