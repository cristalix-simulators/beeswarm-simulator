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

    private boolean hideBees;

    @Override
    public PlayerSettingsDocument<BeeSwarmPlayerSettings> write(BeeSwarmPlayerSettings settings) {
        super.write(settings);
        setHideBees(settings.isHideBees());
        return this;
    }

    @Override
    public BeeSwarmPlayerSettings read(SimulatorPlayer simulatorPlayer) {
        BeeSwarmPlayerSettings settings = super.read(simulatorPlayer);
        settings.setHideBees(isHideBees());
        return settings;
    }

}
