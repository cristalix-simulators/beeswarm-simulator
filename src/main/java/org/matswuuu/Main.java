package org.matswuuu;

import lombok.Getter;
import me.func.mod.Anime;
import me.func.mod.Kit;
import me.func.mod.conversation.ModLoader;
import org.bukkit.command.CommandExecutor;
import org.bukkit.event.Listener;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Cmd;
import org.matswuuu.annotations.Event;
import org.matswuuu.annotations.Thread;
import org.matswuuu.events.PlayerBeeSwarmLoaded;
import org.matswuuu.field.Field;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.item.shopItem.armor.Bag;
import org.matswuuu.item.shopItem.armor.Belt;
import org.matswuuu.item.shopItem.armor.Boots;
import org.matswuuu.item.shopItem.armor.Hat;
import org.matswuuu.item.shopItem.sprinkler.Sprinkler;
import org.matswuuu.item.shopItem.tool.Tool;
import org.matswuuu.utils.Worlds;
import org.reflections.Reflections;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.ModTransfer;

public class Main extends JavaPlugin {
    @Getter
    public static Main instance;

    private static final Reflections reflections = new Reflections("org.matswuuu");

    @Override
    public void onEnable() {
        instance = this;

        Wada wada = Wada.initialize(this);

        ModTransfer.registerChannel("beeswarm:loaded", (p, data) -> new PlayerBeeSwarmLoaded(p).callEvent());

        RealmInfo realmInfo = IRealmService.get().getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setReadableName("MATS-TEST-1");
        realmInfo.setGroupName("mats-test");
        realmInfo.setMaxPlayers(10);

        Anime.include(Kit.HEALTH_BAR, Kit.EXPERIMENTAL, Kit.STANDARD);

        wada.getModLoader().loadModsFromFolder(true);

        ModLoader.loadAll("mods/"); // Загружаем все моды из папки mods
        ModLoader.onJoining("mod-bundle.jar");

        initializeEnums();
        registerEvents();
        registerCommands();
        startThreads();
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

    private void registerEvents() {
        PluginManager pm = getServer().getPluginManager();

        reflections.getTypesAnnotatedWith(Event.class).forEach(c -> {
            try {
                pm.registerEvents((Listener) c.newInstance(), this);
            } catch (InstantiationException | IllegalAccessException ignore) {}
        });
    }

    private void registerCommands() {
        reflections.getTypesAnnotatedWith(Cmd.class).forEach(c -> {
            try {
                Cmd cmd = c.getAnnotation(Cmd.class);

                getCommand(cmd.name()).setExecutor((CommandExecutor) c.newInstance());
            } catch (InstantiationException | IllegalAccessException ignore) {}
        });
    }

    private void startThreads() {
        reflections.getTypesAnnotatedWith(Thread.class).forEach(c -> {
            try {
                BukkitRunnable runnable = (BukkitRunnable) c.newInstance();
                Thread thread = c.getAnnotation(Thread.class);

                runnable.runTaskTimer(this, thread.delay(), thread.period());
            } catch (InstantiationException | IllegalAccessException ignore) {}
        });
    }
}
