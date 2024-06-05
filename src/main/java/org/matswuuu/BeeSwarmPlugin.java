package org.matswuuu;

import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftServer;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.plugin.java.JavaPlugin;
import org.matswuuu.injection.GuiceInjector;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.core.tide.BukkitTideService;
import ru.cristalix.core.tide.ITideService;
import ru.cristalix.wada.Wada;

import java.util.ArrayList;
import java.util.UUID;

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