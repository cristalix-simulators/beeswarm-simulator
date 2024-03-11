package org.matswuuu;

import com.google.inject.Guice;
import lombok.val;
import me.func.mod.Anime;
import me.func.mod.Kit;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.*;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.events.PlayerBeeSwarmLoaded;
import org.matswuuu.events.EventListener;
import org.matswuuu.utils.GuiceInjector;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.ModTransfer;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.function.Consumer;


public class BeeSwarm extends JavaPlugin {
    public static final String CONFIG_PATH = "beeswarm/";
    public static BeeSwarm instance;

    private static final Reflections reflections = new Reflections(
            "org.matswuuu", Scanners.FieldsAnnotated, Scanners.TypesAnnotated);

    @Override
    public void onEnable() {
        instance = this;

        val wada = Wada.initialize(this);
        wada.getModLoader().loadModsFromFolder(true);

        ModTransfer.registerChannel("bss:loaded", (p, data) -> new PlayerBeeSwarmLoaded(p).callEvent());

        RealmInfo realmInfo = IRealmService.get().getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setReadableName("MATS-TEST-1");
        realmInfo.setGroupName("mats-test");
        realmInfo.setMaxPlayers(10);

        Anime.include(Kit.EXPERIMENTAL, Kit.STANDARD);

        registerCommands();
        startThreads();

        new GuiceInjector();
    }

    private void registerCommands() {
        val classes = reflections.getTypesAnnotatedWith(Cmd.class);
        for (val c : classes) {
            try {
                val cmd = c.getAnnotation(Cmd.class);
                val executor = (CommandExecutor) c.getDeclaredConstructor().newInstance();

                getCommand(cmd.name()).setExecutor(executor);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                    NoSuchMethodException ignore) {}
        }
    }

    private void startThreads() {
        val classes = reflections.getTypesAnnotatedWith(RepeatingTask.class);
        for (val c : classes) {
            try {
                val runnable = (BukkitRunnable) c.getDeclaredConstructor().newInstance();
                val thread = c.getAnnotation(RepeatingTask.class);

                runnable.runTaskTimer(this, thread.delay(), thread.period());
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                     NoSuchMethodException ignore) {}
        }
    }

    /*
    todo:
        mobs + bosses,
        sprouts,
         amulets,
        boards,
        quests,
        badges,
        fireflies
     */
}
