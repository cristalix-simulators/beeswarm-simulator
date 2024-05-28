package org.matswuuu.invoice.booster;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.invoice.UserDonateEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.booster.Booster;
import ru.cristalix.wada.module.booster.IBoosterDispatcher;
import ru.cristalix.wada.util.Color;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RepeatingTask(period = 1)
@GsonDeserializer(clazz = BoosterData.class, files = {"booster"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoosterManager extends BukkitRunnable implements InitializableManager, JsonDeserializer<BoosterData> {

    IBoosterDispatcher boosterDispatcher = Wada.get().getBoosterDispatcher();
    Map<String, BoosterData> boosters = new HashMap<>();
    Map<BoosterData, List<String>> globalQueue = new HashMap<>();
    Map<BoosterData, Map<UUID, Integer>> localQueue = new HashMap<>();
    Map<BoosterData, Booster> globalActive = new HashMap<>();
    Map<BoosterData, Map<UUID, Booster>> localActive = new HashMap<>();
    GsonManager gsonManager;
    UserRepository userRepository;

    @Override
    public void initialize() {
        List<BoosterData> list = gsonManager.getGsonList("donate/booster.json");
        for (val booster : list) {
            boosters.put(booster.name(), booster);
            globalQueue.put(booster, new ArrayList<>());
            localQueue.put(booster, new HashMap<>());
        }
    }

    @Override
    public void run() {
        for (val e : globalQueue.entrySet()) {
            val boosterData = e.getKey();

            if (globalActive.containsKey(boosterData)) {
                val currentBooster = globalActive.get(boosterData);
                if (currentBooster.isExpired()) endGlobalBooster(boosterData);
            } else {
                val list = e.getValue();
                if (list.isEmpty()) continue;

                val next = list.getFirst();
                list.remove(next);
                startGlobalBooster(boosterData, next);
            }
        }

        for (val e : localQueue.entrySet()) {
            val boosterData = e.getKey();
            val queueMap = e.getValue();
            val map = localActive.get(boosterData);

            for (val e1 : queueMap.entrySet()) {
                val uuid = e1.getKey();

                if ((map != null) && map.containsKey(uuid)) {
                    val booster = localActive.get(boosterData).get(uuid);
                    if (booster.isExpired()) endLocalBooster(uuid, boosterData);
                } else {
                    if ((map != null) && (e1.getValue() == 0)) {
                        map.remove(uuid);
                    } else {
                        queueMap.computeIfPresent(uuid, (_, v) -> v - 1);
                        startLocalBooster(uuid, boosterData);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        if (event.getCategory() != TransactionCategory.BOOSTER) return;

        val user = event.getUser();
        val player = user.getPlayer();
        val name = event.getName();
        val amount = event.getAmount();
        val boosterData = boosters.get(name);
        val global = boosterData.global();

        for (int i = 0; i < amount; i++) {
            if (global) {
                globalQueue.get(boosterData).add(player.getName());
            } else {
                val uuid = player.getUniqueId();
                val map = localQueue.get(boosterData);

                map.putIfAbsent(uuid, 0);
                map.computeIfPresent(uuid, (_, v) -> v + 1);
            }
        }
    }

    private void changeStats(BoosterData boosterData, double percent) {
        for (val player : Bukkit.getOnlinePlayers()) {
            User user = player.getBungeePlayer();
            userRepository.changeStats(user, boosterData.buff(), percent);
        }
    }

    private Booster createBooster(BoosterData boosterData, String playerName) {
        val global = boosterData.global();
        return boosterDispatcher.boosterBuilder()
                .emoji(boosterData.emoji())
                .boost("+100%")
                .player(global ? playerName : "beeswarm.boost.local")
                .color(Color.LIGHT_BLUE)
                .time(TimeUnit.HOURS.toSeconds(boosterData.hours()))
                .canThx(global)
                .build();
    }

    private void startGlobalBooster(BoosterData boosterData, String playerName) {
        changeStats(boosterData, 1);

        val booster = createBooster(boosterData, playerName);
        globalActive.put(boosterData, booster);
        boosterDispatcher.addGlobalBooster(booster);
    }

    private void endGlobalBooster(BoosterData boosterData) {
        changeStats(boosterData, -1);
        globalActive.remove(boosterData);
    }

    public void startLocalBooster(UUID uuid, BoosterData boosterData) {
        val player = Bukkit.getPlayer(uuid);
        User user = player.getBungeePlayer();
        userRepository.changeStats(user, boosterData.buff(), 1);

        val booster = createBooster(boosterData, null);
        booster.send(player);

        localActive.putIfAbsent(boosterData, new HashMap<>());
        localActive.get(boosterData).put(uuid, booster);
    }

    public void endLocalBooster(UUID uuid, BoosterData boosterData) {
        val player = Bukkit.getPlayer(uuid);
        User user = player.getBungeePlayer();
        userRepository.changeStats(user, boosterData.buff(), -1);

        localActive.get(boosterData).remove(user.getUuid());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        for (val k : globalActive.keySet())
            userRepository.changeStats(user, k.buff(), 1);

        val uuid = user.getUuid();
        for (val e : localActive.entrySet()) {
            val map = e.getValue();
            if (map.containsKey(uuid)) {
                userRepository.changeStats(user, e.getKey().buff(), 1);
                map.get(uuid).send(player);
            }
        }
    }

    private void thx(User user, String message) {
        val honey = user.getHoney();
        val received = honey * 0.05;

        user.setHoney(honey + received);
        MessageUtil.sendMessage(user, message,
                user.getPlayer().getName(), Utils.formatNumber(received));
    }

    public void thx(User user) {
        val uuid = user.getUuid();
        for (val boost : boosterDispatcher.getGlobalBoosters()) {
            if (!boost.thxPlayer(uuid)) continue;

            val owner = Bukkit.getPlayer(boost.getPlayer());
            User ownerUser = owner.getBungeePlayer();
            if (ownerUser.equals(user)) continue;

            thx(ownerUser, "beeswarm.boost.thx1");
            thx(user, "beeswarm.boost.thx");
        }
    }

    @Override
    public BoosterData deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val global = jsonObject.get("global").getAsBoolean();
        val buff = Stats.valueOf(jsonObject.get("buff").getAsString());
        val emoji = jsonObject.get("emoji").getAsString();
        val hours = jsonObject.get("hours").getAsInt();

        return new BoosterData(name, global, buff, emoji, hours);
    }

}