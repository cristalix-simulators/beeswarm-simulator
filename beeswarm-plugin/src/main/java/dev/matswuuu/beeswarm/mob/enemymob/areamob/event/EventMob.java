package dev.matswuuu.beeswarm.mob.enemymob.areamob.event;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.AreaMob;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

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

//    public EventMob(String name, String localizedName, String description, int maxHealth, int damage,
//                    double speed, float width, float height, int battlePoints, AxisAlignedBB area, Field field) {
////        super(name, localizedName, description, maxHealth, damage, speed, width, height,
////                battlePoints, 0, 0, null, false, area, 1);
//        this.field = field;
//    }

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
