package org.matswuuu.invoice.booster;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.invoice.UserDonateEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.booster.Booster;
import ru.cristalix.wada.module.booster.IBoosterDispatcher;
import ru.cristalix.wada.util.Color;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RepeatingTask(period = 1)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class BoosterService {

//    IBoosterDispatcher boosterDispatcher = Wada.get().getBoosterDispatcher();
//    Map<BoosterData, List<String>> globalQueue = new HashMap<>();
//    Map<BoosterData, Map<UUID, Integer>> localQueue = new HashMap<>();
//    Map<BoosterData, Booster> globalActive = new HashMap<>();
//    Map<BoosterData, Map<UUID, Booster>> localActive = new HashMap<>();
//    UserRepository userRepository;
//    @Qualifier("boosters")
//    Map<String, BoosterData> boosters = new HashMap<>();
//
//    @PostConstruct
//    public void init() {
//        for (var booster : boosters) {
//            boosters.put(booster.name(), booster);
//            globalQueue.put(booster, new ArrayList<>());
//            localQueue.put(booster, new HashMap<>());
//        }
//    }
//
//    @Override
//    public void run() {
//        for (var e : globalQueue.entrySet()) {
//            var boosterData = e.getKey();
//
//            if (globalActive.containsKey(boosterData)) {
//                var currentBooster = globalActive.get(boosterData);
//                if (currentBooster.isExpired()) endGlobalBooster(boosterData);
//            } else {
//                var list = e.getValue();
//                if (list.isEmpty()) continue;
//
//                var next = list.getFirst();
//                list.remove(next);
//                startGlobalBooster(boosterData, next);
//            }
//        }
//
//        for (var e : localQueue.entrySet()) {
//            var boosterData = e.getKey();
//            var queueMap = e.getValue();
//            var map = localActive.get(boosterData);
//
//            for (var e1 : queueMap.entrySet()) {
//                var uuid = e1.getKey();
//
//                if ((map != null) && map.containsKey(uuid)) {
//                    var booster = localActive.get(boosterData).get(uuid);
//                    if (booster.isExpired()) endLocalBooster(uuid, boosterData);
//                } else {
//                    if ((map != null) && (e1.getValue() == 0)) {
//                        map.remove(uuid);
//                    } else {
//                        queueMap.computeIfPresent(uuid, (_, v) -> v - 1);
//                        startLocalBooster(uuid, boosterData);
//                    }
//                }
//            }
//        }
//    }

}