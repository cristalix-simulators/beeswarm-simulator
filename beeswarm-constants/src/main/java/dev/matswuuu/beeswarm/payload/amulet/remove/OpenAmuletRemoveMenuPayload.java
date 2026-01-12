package dev.matswuuu.beeswarm.payload.amulet.remove;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import lombok.Value;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Value
public class OpenAmuletRemoveMenuPayload {

    List<Amulet> amulets;
    Map<String, Collection<AbstractItem>> rewards;

}
