package dev.matswuuu.beeswarm.service.service.donate.booster;

import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterType;
import org.springframework.stereotype.Service;

@Service
public class LocalBoosterService implements BoosterService {

    private static final String KEY = "%s:%s";

    @Override
    public boolean boosterMatch(BoosterData boosterData) {
        return boosterData.getBoosterType() == BoosterType.LOCAL;
    }

    @Override
    public String getKey(BoosterData boosterData) {
        return KEY.formatted(
                boosterData.getBoosterName(), boosterData.getOwnerId());
    }

}

