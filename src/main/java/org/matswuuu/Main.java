package org.matswuuu;

import javassist.compiler.ast.FieldDecl;
import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import me.func.mod.Kit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Cmd;
import org.matswuuu.annotations.Event;
import org.matswuuu.annotations.PlayerConsumer;
import org.matswuuu.annotations.Thread;
import org.matswuuu.events.PlayerBeeSwarmLoaded;
import org.matswuuu.events.PlayerListener;
import org.matswuuu.field.Field;
import org.matswuuu.hive.Hive;
import org.matswuuu.item.ingredients.craftable.usable.BoostItem;
import org.matswuuu.item.ingredients.craftable.CraftableItem;
import org.matswuuu.item.ingredients.craftable.usable.field.FieldDice;
import org.matswuuu.item.ingredients.special.SpecialManager;
import org.matswuuu.item.shopItem.Shop;
import org.matswuuu.item.shopItem.armor.Bag;
import org.matswuuu.item.shopItem.armor.Belt;
import org.matswuuu.item.shopItem.armor.Boots;
import org.matswuuu.item.shopItem.armor.Hat;
import org.matswuuu.item.shopItem.sprinkler.Sprinkler;
import org.matswuuu.item.shopItem.tool.Tool;
import org.matswuuu.utils.Worlds;
import org.reflections.Reflections;
import org.reflections.scanners.FieldAnnotationsScanner;
import org.reflections.scanners.Scanners;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.ModTransfer;

import java.sql.Ref;
import java.util.function.Consumer;

public class Main extends JavaPlugin {
    @Getter
    public static Main instance;

    private static final Reflections reflections = new Reflections(
            "org.matswuuu", Scanners.FieldsAnnotated, Scanners.TypesAnnotated);

    @Override
    public void onEnable() {
        instance = this;

        val wada = Wada.initialize(this);
        wada.getModLoader().loadModsFromFolder(true);

        ModTransfer.registerChannel("beeswarm:loaded", (p, data) -> new PlayerBeeSwarmLoaded(p).callEvent());

        RealmInfo realmInfo = IRealmService.get().getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setReadableName("MATS-TEST-1");
        realmInfo.setGroupName("mats-test");
        realmInfo.setMaxPlayers(10);

        Anime.include(Kit.HEALTH_BAR, Kit.EXPERIMENTAL, Kit.STANDARD);

        initialize();
        registerEvents();
        registerCommands();
        startThreads();
        registerConsumers();
    }

    private void initialize() {
        val tool = Tool.SCOOPER;
        val sprinkler = Sprinkler.BASIC;
        val bag = Bag.JAR;
        val hat = Hat.HELMET;
        val belt = Belt.BELT_POCKET;
        val boots = Boots.BASIC_BOOTS;
        val field = FieldDice.FIELD_DICE;

        val craftableItem = CraftableItem.MOON_CHARM;
        val boostItem = BoostItem.OIL;

        val sunflower = Field.SUNFLOWER;
        val start = Worlds.START;
        val shop = Shop.NOOB_SHOP;

        new SpecialManager();
    }

    private void registerEvents() {
        val pm = getServer().getPluginManager();

        reflections.getTypesAnnotatedWith(Event.class).forEach(c -> {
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
        reflections.getTypesAnnotatedWith(Thread.class).forEach(c -> {
            try {
                val runnable = (BukkitRunnable) c.newInstance();
                val thread = c.getAnnotation(Thread.class);

                runnable.runTaskTimer(this, thread.delay(), thread.period());
            } catch (InstantiationException | IllegalAccessException ignore) {}
        });
    }

    @SuppressWarnings("unchecked")
    private void registerConsumers() {
        reflections.getFieldsAnnotatedWith(PlayerConsumer.class).forEach(f -> {
            Consumer<Player> consumer = player -> {};
            try {
                PlayerListener.getMoveConsumers().add((Consumer<Player>) f.get(consumer));
            } catch (IllegalAccessException ignore) {}
        });
    }

    /*
    todo:
        mobs + bosses,
        sprouts,
        boosters,
        usable items,
        amulets,
        boards,
        quests,
        badges,
        fireflies
     */
}
