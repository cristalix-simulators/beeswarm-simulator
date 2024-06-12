package org.matswuuu;

import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.matswuuu.injection.GuiceInjector;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.wada.Wada;

public final class BeeSwarmPlugin extends JavaPlugin {

    public static final String CONFIG_PATH = "beeswarm/";

    @Override
    public void onEnable() {
        val realmInfo = IRealmService.get().getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setReadableName("BSS");
        realmInfo.setGroupName("bss");
        realmInfo.setMaxPlayers(50);

        val wada = Wada.initialize(this);
        wada.getModLoader().loadModsFromFolder(true);

        new GuiceInjector(this).inject();
    }

}