package org.matswuuu;

import lombok.val;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.matswuuu.injection.GuiceInjector;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.wada.Wada;

public final class BeeSwarmPlugin extends JavaPlugin implements Listener {

    public static final String CONFIG_PATH = "beeswarm/";

    @Override
    public void onEnable() {
        val realmInfo = IRealmService.get().getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setReadableName("MATS-TEST-1");
        realmInfo.setGroupName("mats-test");
        realmInfo.setMaxPlayers(10);

        val wada = Wada.initialize(this);
        wada.getModLoader().loadModsFromFolder(true);

        new GuiceInjector(this).inject();
    }

    /*
    todo:
        boards,
        donate menu,
        bee abilities // 90%
     */

}