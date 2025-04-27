package dev.matswuuu.beeswarm.entity.mob.celebration.easter;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.EntityRabbit;
import org.bukkit.Location;
import org.bukkit.entity.Rabbit;

import java.util.Map;
import java.util.UUID;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EasterBunny extends AbstractMob<EntityRabbit> {

    long dieTime;
    UUID playerId;
    Rabbit.Type rabbitType;
    double radius;
    EffectContainer effect;

    @Setter
    @NonFinal
    boolean near;

    @Override
    public EntityRabbit createEntity(Location spawnLocation, UUID playerId) {
        entity = new EntityEasterBunny(spawnLocation);
        entity.getCustomNBT().setUUID(NBTKey.OWNER_ID, playerId);
        entity.setRabbitType(rabbitType.ordinal());
        spawnEntity(spawnLocation);
        return entity;
    }

}
