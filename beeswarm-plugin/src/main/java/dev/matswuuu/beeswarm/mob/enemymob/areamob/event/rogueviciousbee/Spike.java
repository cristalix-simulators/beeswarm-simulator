package dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee;

import dev.matswuuu.beeswarm.token.PublicToken;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftArmorStand;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import ru.cristalix.core.nbt.NbtBase;
import ru.cristalix.core.nbt.NbtString;

import java.util.concurrent.TimeUnit;

public class Spike extends PublicToken {

    public Spike(Location location) {
        super("spike", 3, TimeUnit.SECONDS);
        create(location);
    }

    @Override
    public void create(Location location) {
        super.create(location.clone().add(0.5, 0, 0.5));
        entity.setHelmet(null);
    }

    @Override
    public void rotate() {

    }

    public int getEntityId() {
        return entity.getEntityId();
    }

    public void appear() {
        entity.setHelmet(itemTexture);
    }

}
