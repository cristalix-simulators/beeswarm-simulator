package dev.matswuuu.beeswarm.payload.hive.jelly;

import dev.matswuuu.beeswarm.data.rare.Rarity;
import lombok.Value;

import java.util.Map;

@Value
public class LoadJellyModalPayload {

    int beeIndex;
    String itemName;
    long itemAmount;
    Map<Rarity, Double> rarityProbabilities;
    double giftedProbability;

}
