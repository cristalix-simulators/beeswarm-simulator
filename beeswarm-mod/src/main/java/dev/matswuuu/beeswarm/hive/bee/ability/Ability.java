package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.token.Token;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Ability extends Token {

    int beeIndex;

    public Ability(UUID uuid, int beeIndex, Location location, ItemStack texture) {
        super(uuid, location, texture);
        this.beeIndex = beeIndex;
    }

}
