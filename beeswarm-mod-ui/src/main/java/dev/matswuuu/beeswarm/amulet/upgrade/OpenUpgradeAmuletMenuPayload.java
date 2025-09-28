package dev.matswuuu.beeswarm.amulet.upgrade;

import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.Value;

import java.util.List;
import java.util.Map;

@Value
public class OpenUpgradeAmuletMenuPayload {

    List<Amulet> amulets;
    int amuletIndex;
    Map<String, Long> upgradeItems;
    Map<String, AbstractItem> playerItems;

}
