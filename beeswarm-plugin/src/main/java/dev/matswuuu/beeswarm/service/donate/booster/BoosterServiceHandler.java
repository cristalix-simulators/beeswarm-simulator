package dev.matswuuu.beeswarm.service.donate.booster;

import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import java.util.*;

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
