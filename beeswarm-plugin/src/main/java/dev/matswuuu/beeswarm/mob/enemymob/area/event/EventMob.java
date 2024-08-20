package dev.matswuuu.beeswarm.mob.enemymob.area.event;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.mob.enemymob.EntityEnemyMob;
import dev.matswuuu.beeswarm.mob.enemymob.area.AreaMob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;

import java.util.*;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class EventMob extends AreaMob {

    Map<UUID, Integer> attackers = new HashMap<>();
    Set<UUID> active = new HashSet<>();
    boolean gifted = 5 <= new Random().nextInt(100);
    Field field;

    @NonFinal
    FlowerBlock targetLocation;

    @Override
    public EntityEnemyMob createEntity(Location location) {
        entity = EntityEventMob.builder()
                .spawnLocation(location)
                .enemyMob(this)
                .build();
        var craftWorld = ((CraftWorld) location.getWorld());
        craftWorld.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);

        return entity;
    }

    public List<? extends Player> getActivePlayers() {
        return active.stream().map(Bukkit::getPlayer).toList();
    }

    public boolean hasActive(UUID uuid) {
        return active.contains(uuid);
    }

    public void addActive(UUID uuid) {
        active.add(uuid);
        if (!attackers.containsKey(uuid)) attackers.put(uuid, 0);
    }

    public void removeActive(UUID uuid) {
        active.remove(uuid);
    }

    public void addAttackerDamage(UUID uuid, int damage) {
        attackers.merge(uuid, damage, Integer::sum);
    }

}
