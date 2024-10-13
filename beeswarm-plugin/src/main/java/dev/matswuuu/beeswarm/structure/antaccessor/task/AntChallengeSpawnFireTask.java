package dev.matswuuu.beeswarm.structure.antaccessor.task;

import dev.matswuuu.beeswarm.entity.mob.enemy.ant.fire.FireAnt;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeManager;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import gg.cristalix.core.addon.DMaterial;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.Entity;
import net.minecraft.server.v1_12_R1.MCUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Scheduler(period = 2)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AntChallengeSpawnFireTask implements Runnable {

    Set<FireBlock> fireBlocks = new HashSet<>();
    AntChallengeManager antChallengeManager;

    @Override
    public void run() {
        for (var e : antChallengeManager.getActive().entrySet()) {
            var player = Bukkit.getPlayer(e.getKey());
            updateBlocks(player);

            for (var ant : e.getValue().getAnts()) {
                if (ant instanceof FireAnt) createBlocks(player, ant.getEntity());
            }
        }
    }

    private void updateBlocks(Player player) {
        var playerBlock = player.getLocation().getBlock();
        var iterator = fireBlocks.iterator();
        while (iterator.hasNext()) {
            var fireBlock = iterator.next();

            var block = fireBlock.block();
            if (block.equals(playerBlock) &&
                    fireBlock.playerId().equals(player.getUniqueId())) {
                player.setFireTicks(70);
                PlayerUtil.getEntity(player).fireDamage = 5;
            }

            if (fireBlock.timeRemove() < System.currentTimeMillis()) {
                iterator.remove();
                BlockUtil.sendFakeBlock(player, block, DMaterial.TORCHFLOWER, 0);
            }
        }
    }

    private void createBlocks(Player player, Entity entity) {
        var entityBlock = MCUtil.toLocation(entity).getBlock();
        fireBlocks.add(new FireBlock(player.getUniqueId(),
                entityBlock, System.currentTimeMillis() + 4_000));
        BlockUtil.sendFakeBlock(player, entityBlock, Material.FIRE, 0);
    }

    private record FireBlock(UUID playerId, Block block, long timeRemove) {

    }

}
