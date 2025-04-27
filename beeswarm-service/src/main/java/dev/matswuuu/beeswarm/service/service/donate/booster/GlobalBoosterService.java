package dev.matswuuu.beeswarm.service.service.donate.booster;

import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlobalBoosterService implements BoosterService {

    @Override
    public boolean boosterMatch(BoosterData boosterData) {
        return boosterData.getBoosterType() == BoosterType.GLOBAL;
    }

    @Override
    public String getKey(BoosterData boosterData) {
        return boosterData.getBoosterName();
    }

}
