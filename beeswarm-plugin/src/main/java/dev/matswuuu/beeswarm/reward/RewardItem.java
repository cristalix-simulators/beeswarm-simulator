package dev.matswuuu.beeswarm.reward;

public record RewardItem(String itemName,
                         int min,
                         int max,
                         double probability) {

}
