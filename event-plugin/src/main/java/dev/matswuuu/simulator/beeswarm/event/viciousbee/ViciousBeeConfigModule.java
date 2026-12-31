package dev.matswuuu.simulator.beeswarm.event.viciousbee;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.config.ViciousBeeConfig;
import dev.matswuuu.simulator.event.config.ArenaConfigModule;
import lombok.Getter;

@Getter
public class ViciousBeeConfigModule extends ArenaConfigModule {

    private ConfigSupplier<ViciousBeeConfig> viciousBeeConfig;

    @Override
    public String getPath() {
        return "viciousBee";
    }

    @Override
    public void registerConfigs(ConfigurationService service) {
        super.registerConfigs(service);
        this.viciousBeeConfig = service.registerConfig(ViciousBeeConfig.class, "simulator.event.viciousBee.boss");
    }

}
