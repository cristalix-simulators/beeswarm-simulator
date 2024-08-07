package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.springframework.data.annotation.Transient;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprinkler extends AbstractShopItem {

    int count;
    int radius;
    int rate;
    BadgeType badge;

    LinkedHashMap<FlowerBlock, Collection<Block>> blocks = new LinkedHashMap<>();

    public Sprinkler(String name, long price, int count,
                     int radius, int rate, String badge) {
        super(name, "sprinkler-shop", price, Map.of(), Map.of(), "SPRINKLER");
        this.count = count;
        this.radius = radius;
        this.rate = rate;
        this.badge = BadgeType.valueOf(badge);
    }

}
