package org.matswuuu;

import lombok.val;
import me.func.mod.Anime;
import me.func.mod.Kit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.*;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.utils.GuiceInjector;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.ModTransfer;

import java.lang.reflect.InvocationTargetException;


public class BeeSwarm extends JavaPlugin {
    public static final String CONFIG_PATH = "beeswarm/";

    @Override
    public void onEnable() {
        val wada = Wada.initialize(this);
        wada.getModLoader().loadModsFromFolder(true);

        ModTransfer.registerChannel("bss:loaded", (p, data) -> new PlayerBeeSwarmLoadedEvent(p).callEvent());

        RealmInfo realmInfo = IRealmService.get().getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setReadableName("MATS-TEST-1");
        realmInfo.setGroupName("mats-test");
        realmInfo.setMaxPlayers(10);

        Anime.include(Kit.EXPERIMENTAL, Kit.STANDARD);

        new GuiceInjector(this);
    }

    /*
    todo:
        mobs + bosses,
        sprouts,
        boards,
        quests,
        badges,
        fireflies
     */
}
