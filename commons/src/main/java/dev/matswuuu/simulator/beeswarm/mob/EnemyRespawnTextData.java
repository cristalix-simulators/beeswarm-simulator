package dev.matswuuu.simulator.beeswarm.mob;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.visual.VisualObjectData;
import lombok.Data;

import java.util.UUID;

/**
 * The countdown shown over the spawn point of a killed mob until it can respawn, drawn for the
 * mob's owner only.
 */
@Data
public class EnemyRespawnTextData implements VisualObjectData {

    public static final String TYPE = "enemy-respawn-text";

    @SerializedName("id")
    private UUID id;
    /**
     * Where the text floats: x, y, z.
     */
    @SerializedName("pos")
    private double[] pos;
    @SerializedName("displayName")
    private String displayName;
    @SerializedName("level")
    private int level;
    /**
     * How many milliseconds are left until the mob can respawn, as of when the server sent the text.
     */
    @SerializedName("millisLeft")
    private long millisLeft;

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getKey() {
        return null;
    }

}
