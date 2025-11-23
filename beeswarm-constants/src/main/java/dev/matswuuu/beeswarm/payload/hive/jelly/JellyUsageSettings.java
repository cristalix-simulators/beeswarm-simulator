package dev.matswuuu.beeswarm.payload.hive.jelly;

import dev.matswuuu.beeswarm.data.rare.Rarity;
import lombok.Value;

@Value
public class JellyUsageSettings {

    Rarity requiredRarity;
    boolean requireGifted;

}
