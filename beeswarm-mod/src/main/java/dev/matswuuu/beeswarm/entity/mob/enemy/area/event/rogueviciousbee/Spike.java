package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.sprukkit.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.UUID;

public class Spike extends AbstractEntity<Spike> {

    public Spike(Location location) {
        this.width = 2;
        this.height = 3;
        this.location = location;
        setTexture(ItemBuilder.builder(Item.of(337))
                .tagCompound("beeswarm", "spike")
                .get());
    }

}
