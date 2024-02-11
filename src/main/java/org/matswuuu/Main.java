package org.matswuuu;

import lombok.Getter;
import lombok.Setter;
import me.func.mod.Anime;
import me.func.mod.Kit;
import me.func.mod.conversation.ModLoader;
import me.func.mod.ui.token.TokenGroup;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.matswuuu.commands.Locs;
import org.matswuuu.events.PlayerBeeSwarmLoaded;
import org.matswuuu.events.PlayerListener;
import org.matswuuu.field.Field;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.item.shopItem.ShopItem;
import org.matswuuu.item.shopItem.armor.Bag;
import org.matswuuu.item.shopItem.armor.Belt;
import org.matswuuu.item.shopItem.armor.Boots;
import org.matswuuu.item.shopItem.armor.Hat;
import org.matswuuu.item.shopItem.sprinkler.Sprinkler;
import org.matswuuu.item.shopItem.tool.Tool;
import org.matswuuu.user.User;
import org.matswuuu.utils.Worlds;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.wada.IModLoader;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.ModTransfer;

public class Main extends JavaPlugin {
    @Getter
    public static Main instance;

    @Getter @Setter
    public static TokenGroup tokenGroup;

    @Override
    public void onEnable() {
        instance = this;

        System.out.println("bs");

        Wada wada = Wada.initialize(this);

        ModTransfer.registerChannel("beeswarm:loaded", (player, data) -> new PlayerBeeSwarmLoaded(player).callEvent());

        RealmInfo realmInfo = IRealmService.get().getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setReadableName("MATS-TEST-1");
        realmInfo.setGroupName("mats-test");
        realmInfo.setMaxPlayers(100);

        Anime.include(Kit.HEALTH_BAR, Kit.EXPERIMENTAL, Kit.STANDARD);

        IModLoader imodload = wada.getModLoader();
        imodload.loadModsFromFolder(true);

        ModLoader.loadAll("mods/"); // Загружаем все моды из папки mods
        ModLoader.onJoining("mod-bundle.jar");

        SlotManager.registerChannels();

        registerEvents();
        registerCommands();
        initializeEnums();
        startThreads();
    }

    private void registerEvents() {
        PluginManager pm = getServer().getPluginManager();

        pm.registerEvents(new PlayerListener(), this);
    }

    private void registerCommands() {
        getCommand("locs").setExecutor(new Locs());
    }

    private void initializeEnums() {
        Tool tool = Tool.SCOOPER;
        Sprinkler sprinkler = Sprinkler.BASIC;
        Bag bag = Bag.JAR;
        Hat hat = Hat.HELMET;
        Belt belt = Belt.BELT_POCKET;
        Boots boots = Boots.BASIC_BOOTS;

        Field sunflower = Field.SUNFLOWER;
        Worlds start = Worlds.START;
        Shop shop = Shop.NOOB_SHOP;
    }

    private void startThreads() {
        new Field.Updater().runTaskTimer(this, 0, 20 * 3);
        new User.HudUpdater().runTaskTimer(this, 0, 20);
    }
}
