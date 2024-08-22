package dev.matswuuu.beeswarm.mob.enemy.ant.fire;

import dev.matswuuu.beeswarm.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.ant.Ant;
import dev.matswuuu.beeswarm.mob.enemy.ant.regular.EntityRegularAnt;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import net.minecraft.server.v1_12_R1.MCUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

@Jacksonized
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FireAnt extends Ant {

    Map<Block, Long> fireBlocks = new HashMap<>();

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation) {
        entity = new EntityRegularAnt(this, spawnLocation);
        spawnEntity(spawnLocation);
        return entity;
    }

    public void updateBlocks(Player player) {
        var entityBlock = MCUtil.toLocation(entity).getBlock();
        var current = System.currentTimeMillis();

        if (fireBlocks.containsKey(entityBlock) &&
                fireBlocks.get(entityBlock) < current) {
            fireBlocks.remove(entityBlock);
            BlockUtil.sendFakeBlock(player, entityBlock, Material.AIR, 0);
        } else if (!fireBlocks.containsKey(entityBlock)) {
            fireBlocks.put(entityBlock, current + 4_000);
            BlockUtil.sendFakeBlock(player, entityBlock, Material.FIRE, 0);
        }
    }

    public void clearBlocks(Player player) {
        for (var block : fireBlocks.keySet())
            BlockUtil.sendFakeBlock(player, block, Material.AIR, 0);
    }

}
