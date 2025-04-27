package dev.matswuuu.beeswarm.service.service.donate.booster;

import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;

public interface BoosterService {

    boolean boosterMatch(BoosterData boosterData);

    /**
     * Возвращает уникальный ключ, по которому хранятся
     * действующие бустеры
     */
    String getKey(BoosterData boosterData);

}
