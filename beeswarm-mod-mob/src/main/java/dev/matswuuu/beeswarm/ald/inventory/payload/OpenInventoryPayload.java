package dev.matswuuu.beeswarm.ald.inventory.payload;

import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.Value;

import java.util.List;
import java.util.Set;

@Value
public class OpenInventoryPayload {

    long vipUntil;
    Set<String> perks;
    List<AbstractItem> equipment;
    List<Amulet> amulets;
    List<AbstractItem> items;

}
