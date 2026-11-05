package dev.matswuuu.simulator.beeswarm.player;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.simulator.beeswarm.egg.RandomBeeEgg;
import dev.matswuuu.simulator.beeswarm.egg.SpecificBeeEgg;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJelly;
import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;

import java.util.Set;

public class BeeSwarmInventory extends SimulatorPlayerInventory {

    private static final Set<String> HIVE_ITEM_TYPES = Set.of(
            Treat.TYPE,
            RandomBeeEgg.TYPE,
            SpecificBeeEgg.TYPE,
            RoyalJelly.TYPE
    );

    @Override
    public String getSection(String itemType) {
        return HIVE_ITEM_TYPES.contains(itemType) ? BeeSwarmInventorySections.HIVE_ITEMS : super.getSection(itemType);
    }

    /**
     * Persistence restores every item under the section it was saved with, so items saved
     * before their type was routed elsewhere would stay in the old section — invisible to
     * their page, and never merged with new stacks, which are added to the current section.
     */
    @Override
    public void setItems(Multimap<String, GameObject> items) {
        Multimap<String, GameObject> sectioned = ArrayListMultimap.create();
        items.values().forEach(item -> sectioned.put(getSection(item), item));
        super.setItems(sectioned);
    }

}
