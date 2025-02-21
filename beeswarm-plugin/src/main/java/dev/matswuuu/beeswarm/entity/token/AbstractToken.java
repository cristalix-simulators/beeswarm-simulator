package dev.matswuuu.beeswarm.entity.token;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.AxisAlignedBB;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractToken {

    @Builder.Default
    UUID id = UUID.randomUUID();
    @Builder.Default
    Collection<UUID> availablePlayers = new HashSet<>();
    @Builder.Default
    long expireAfter = Long.MAX_VALUE;
    String name;

    @Builder.Default
    @NonFinal
    long spawnTime = TimeUtil.millis();
    @NonFinal
    Location location;

    public AxisAlignedBB getBoundingBox() {
        var x = location.getX();
        var y = location.getY();
        var z = location.getZ();
        var side = 0.5;
        return new AxisAlignedBB(
                x - side, y - side, z - side,
                x + side, y + side, z + side
        );
    }

    public boolean isExpired() {
        return spawnTime != -1 && System.currentTimeMillis() - spawnTime > expireAfter;
    }

    public boolean canCollect(UUID playerId) {
        return availablePlayers.isEmpty() || availablePlayers.contains(playerId);
    }

}
