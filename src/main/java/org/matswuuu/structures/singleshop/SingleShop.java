package org.matswuuu.structures.singleshop;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.structures.Structure;
import org.matswuuu.user.User;
import ru.cristalix.core.math.V3;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class SingleShop extends Structure {

    String name;
    String title;
    String description;
    String imageUrl;
    long honeyCost;
    Map<String, Integer> itemCost;
    Consumer<User> buyListener;

    public SingleShop(String world, V3 loc, String name, String title,
                      String description, String imageUrl, long honeyCost,
                      Map<String, Integer> itemCost, Consumer<User> buyListener) {
        super(world, loc, 5, TimeUnit.SECONDS);
        this.name = name;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.honeyCost = honeyCost;
        this.itemCost = itemCost;
        this.buyListener = buyListener;
    }

}
