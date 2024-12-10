package dev.matswuuu.beeswarm.service.donate.booster;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import it.unimi.dsi.fastutil.Hash;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.booster.Booster;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterServiceHandler {

    Map<String, BoosterData> boosters = new HashMap<>();
    Collection<BoosterService<?>> boosterServices;

    public void startBooster(String key, BoosterData boosterData) {
        boosters.put(key, boosterData);
        for (var boosterService : boosterServices)
            boosterService.applyBooster(boosterData);
    }

    public void endBooster(String boosterName) {
        var boosterData = boosters.remove(boosterName);
        for (var boosterService : boosterServices)
            boosterService.removeBooster(boosterData);
    }

    public void applyBoosters(UUID playerId) {
        for (var boosterData : boosters.values()) {
            for (var boosterService : boosterServices)
                boosterService.applyBooster(playerId, boosterData);
        }
    }

}
