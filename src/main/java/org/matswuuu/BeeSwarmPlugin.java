package org.matswuuu;

import com.google.common.collect.ImmutableMap;
import lombok.val;
import me.func.mod.Anime;
import me.func.mod.Kit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.matswuuu.injection.GuiceInjector;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.wada.Wada;

public class BeeSwarmPlugin extends JavaPlugin implements Listener {

    public static final String CONFIG_PATH = "beeswarm/";

    @Override
    public void onEnable() {
        val wada = Wada.initialize(this);
        wada.getModLoader().loadModsFromFolder(true);

        val realmInfo = IRealmService.get().getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setReadableName("MATS-TEST-1");
        realmInfo.setGroupName("mats-test");
        realmInfo.setMaxPlayers(10);

        Anime.include(Kit.EXPERIMENTAL, Kit.STANDARD);

        new GuiceInjector(this).inject();
    }

    /*
    todo:
        mobs + bosses, // 80%
        boards,
        windshrine,
        donate menu,
        bee abilities // 90%
     */
}