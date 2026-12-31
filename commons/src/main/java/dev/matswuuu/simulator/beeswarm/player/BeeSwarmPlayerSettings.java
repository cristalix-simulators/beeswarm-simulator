package dev.matswuuu.simulator.beeswarm.player;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.player.SimulatorPlayerSettings;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class BeeSwarmPlayerSettings extends SimulatorPlayerSettings {

    /**
     * Hides the player's bees. Visual only: the server keeps tracking where every bee is, and
     * nothing in the game logic changes.
     */
    @SerializedName("hideBees")
    private boolean hideBees;

}
