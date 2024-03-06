package org.matswuuu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.inject.Guice;
import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import me.func.mod.Kit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.*;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.events.PlayerBeeSwarmLoaded;
import org.matswuuu.events.PlayerListener;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.ModTransfer;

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

        guice();
        registerEvents();
        registerCommands();
        startThreads();
        registerConsumers();
    }

    private void registerEvents() {
        val pm = getServer().getPluginManager();

        reflections.getTypesAnnotatedWith(EventListener.class).forEach(c -> {
            try {
                pm.registerEvents((Listener) c.newInstance(), this);
            } catch (InstantiationException | IllegalAccessException ignore) {}
        });
    }

    private void registerCommands() {
        reflections.getTypesAnnotatedWith(Cmd.class).forEach(c -> {
            try {
                val cmd = c.getAnnotation(Cmd.class);

                getCommand(cmd.name()).setExecutor((CommandExecutor) c.newInstance());
            } catch (InstantiationException | IllegalAccessException ignore) {}
        });
    }

    private void startThreads() {
        reflections.getTypesAnnotatedWith(RepeatingTask.class).forEach(c -> {
            try {
                val runnable = (BukkitRunnable) c.newInstance();
                val thread = c.getAnnotation(RepeatingTask.class);

                runnable.runTaskTimer(this, thread.delay(), thread.period());
            } catch (InstantiationException | IllegalAccessException ignore) {}
        });
    }

    @SuppressWarnings("unchecked")
    private void registerConsumers() {
        reflections.getFieldsAnnotatedWith(PlayerConsumer.class).forEach(f -> {
            Consumer<Player> consumer = player -> {};
            try {
                PlayerListener.moveConsumers.add((Consumer<Player>) f.get(consumer));
            } catch (IllegalAccessException ignore) {}
        });
    }

    private void guice() {
        val injector = Guice.createInjector();
        reflections.getTypesAnnotatedWith(Manager.class).forEach(c -> {
            System.out.println("guice: " + c);
            injector.getInstance(c);
        });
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
