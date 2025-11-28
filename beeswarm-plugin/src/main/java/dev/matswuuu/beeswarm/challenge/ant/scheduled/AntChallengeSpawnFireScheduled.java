package dev.matswuuu.beeswarm.challenge.ant.scheduled;

import dev.matswuuu.beeswarm.challenge.ant.AntChallengeService;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.fire.FireAnt;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.util.PlayerUtil;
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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AntChallengeSpawnFireScheduled {

    Collection<FireBlock> fireBlocks = new HashSet<>();
    AntChallengeService antChallengeService;
    FieldService fieldService;

    @BukkitSync
    @Scheduled(fixedRate = 50)
    public void update() {
        fireBlocks.removeIf(this::updateBlock);

        for (var e : antChallengeService.getActive().entrySet()) {
            var player = Bukkit.getPlayer(e.getKey());
            var ants = Set.copyOf(e.getValue().getAnts());
            for (var ant : ants) {
                if (ant instanceof FireAnt) createBlocks(player, ant.getEntity());
            }
        }
    }

    private boolean updateBlock(FireBlock fireBlock) {
        var flowerBlock = fireBlock.flowerBlock();
        var block = flowerBlock.getBlock();
        var player = Bukkit.getPlayer(fireBlock.playerId());
        if (player == null) return true;

        if (fireBlock.timeRemove() < System.currentTimeMillis()) {
            BlockUtil.sendFakeBlock(player, block, FlowerBlock.FLOWER, flowerBlock.getFlowerData());
            return true;
        }

        var playerBlock = player.getLocation().getBlock();
        if (block.equals(playerBlock)) {
            player.setFireTicks(70);
            PlayerUtil.getEntity(player).fireDamage = 5;
        }

        return false;
    }

    private void createBlocks(Player player, Entity entity) {
        var entityBlock = MCUtil.toLocation(entity).getBlock();
        var flowerBlock = fieldService.getFlowerBlock(entityBlock);
        if (flowerBlock != null) {
            var fireBlock = new FireBlock(player.getUniqueId(), flowerBlock);
            fireBlocks.add(fireBlock);
            BlockUtil.sendFakeBlock(player, entityBlock, Material.FIRE, 0);
        }
    }

    private record FireBlock(UUID playerId, FlowerBlock flowerBlock, long timeRemove) {

        private static final int LIFETIME = 4_000;

        private FireBlock(UUID playerId, FlowerBlock flowerBlock) {
            this(playerId, flowerBlock, System.currentTimeMillis() + LIFETIME);
        }

    }

}
