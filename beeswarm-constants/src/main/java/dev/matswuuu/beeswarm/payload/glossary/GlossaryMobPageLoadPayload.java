package dev.matswuuu.beeswarm.payload.glossary;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.util.V3;
import lombok.Builder;
import lombok.Value;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;

@Value
public class GlossaryMobPageLoadPayload {

    String pageName;
    LinkedHashMap<String, MobData> mobDataMap;

    @Builder
    @Value
    public static class MobData {

        String name;
        int level;
        int damage;
        int maxHealth;
        int respawnDuration;
        List<AbstractReward> reward;
        String spawnWorld;
        V3 spawnPoint;

        public String getRelativeName() {
            return name.contains("%") ? name.substring(0, name.length() - 2) : name;
        }

        public String getLocalizedName() {
            return String.format(I18NPattern.MOB_LOCALIZED_NAME_PATTERN, getRelativeName());
        }

    }

}
