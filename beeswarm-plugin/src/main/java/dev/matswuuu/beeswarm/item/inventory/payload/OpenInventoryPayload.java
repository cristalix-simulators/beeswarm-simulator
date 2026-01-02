package dev.matswuuu.beeswarm.item.inventory.payload;

import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Set;

@Builder
@Value
public class OpenInventoryPayload {

    long vipUntil;
    Set<String> perks;
    List<AbstractItem> equipment;
    List<Amulet> amulets;
    List<AbstractItem> items;

}
