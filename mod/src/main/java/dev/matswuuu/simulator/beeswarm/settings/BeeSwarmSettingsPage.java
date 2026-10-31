package dev.matswuuu.simulator.beeswarm.settings;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerSettings;
import dev.matswuuu.simulator.player.InventoryMenu;
import dev.matswuuu.simulator.player.SettingsPage;
import gg.cristalix.enginex.element.AbstractElement;

import java.util.List;

public class BeeSwarmSettingsPage extends SettingsPage<BeeSwarmPlayerSettings> {

    public BeeSwarmSettingsPage(InventoryMenu menu) {
        super(menu);
    }

    @Override
    protected Class<BeeSwarmPlayerSettings> getSettingsClass() {
        return BeeSwarmPlayerSettings.class;
    }

    @Override
    protected List<AbstractElement<?>> build(BeeSwarmPlayerSettings settings) {
        List<AbstractElement<?>> rows = super.build(settings);
        rows.add(group("Пчёлы",
                row("Скрывать модели пчёл", toggle(settings.isHideBees(), this.settings::setHideBees))
        ));
        return rows;
    }

}
