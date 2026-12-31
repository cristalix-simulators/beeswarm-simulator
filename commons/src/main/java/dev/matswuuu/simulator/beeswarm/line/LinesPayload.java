package dev.matswuuu.simulator.beeswarm.line;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * Lines the client draws in the world, each one for its own duration.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LinesPayload {

    public static final String CHANNEL = "bss:lines";

    @SerializedName("lines")
    private List<LineData> lines = Collections.emptyList();

}
