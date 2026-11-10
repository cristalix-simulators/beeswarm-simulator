package dev.matswuuu.simulator.beeswarm.text;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * Texts the client shows in the world once and forgets, such as damage dealt to a mob or pollen
 * collected from a flower.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScalingTextsPayload {

    public static final String CHANNEL = "bss:scaling-texts";

    @SerializedName("texts")
    private List<ScalingTextData> texts = Collections.emptyList();

}
