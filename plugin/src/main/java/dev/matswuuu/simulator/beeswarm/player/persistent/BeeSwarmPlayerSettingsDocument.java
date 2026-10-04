package dev.matswuuu.simulator.beeswarm.player.persistent;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerSettings;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.settings.persistence.PlayerSettingsDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class BeeSwarmPlayerSettingsDocument extends PlayerSettingsDocument<BeeSwarmPlayerSettings> {

    @Override
    public PlayerSettingsDocument<BeeSwarmPlayerSettings> write(BeeSwarmPlayerSettings settings) {
        return super.write(settings);
    }

    @Override
    public BeeSwarmPlayerSettings read(SimulatorPlayer simulatorPlayer) {
        BeeSwarmPlayerSettings settings = super.read(simulatorPlayer);
        return settings;
    }

}
