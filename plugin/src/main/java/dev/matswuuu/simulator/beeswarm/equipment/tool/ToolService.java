package dev.matswuuu.simulator.beeswarm.equipment.tool;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.util.CooldownUtils;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import net.minecraft.server.v1_12_R1.PacketPlayInArmAnimation;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import ru.cristalix.core.tinyprotocol.ProtocolInjector;

import java.util.concurrent.TimeUnit;

public class ToolService {

    private final FieldService fieldService;
    private final FlowerService flowerService;

    public ToolService(FieldService fieldService, FlowerService flowerService) {
        this.fieldService = fieldService;
        this.flowerService = flowerService;

        ProtocolInjector.getInstance().register(PacketPlayInArmAnimation.class, event -> {
            Player player = event.getPlayer();
            MinecraftServer.SERVER.postToMainThread(() -> dig(player.getBungeePlayer()));
        }, 0);
    }

    public void dig(BeeSwarmPlayer simulatorPlayer) {
        Tool tool = simulatorPlayer.<Tool>getEquipment(EquipmentType.TOOL).orElse(null);
        if (tool == null) return;

        CooldownUtils.execute(simulatorPlayer.getId() + "-tool-dig", () -> {
            Player player = simulatorPlayer.getPlayer();
            Block standingBlock = player.getLocation().getBlock();
            BlockFace facing = getFacing(player.getLocation().getYaw());
            fieldService.forEachPatternFlower(standingBlock, tool.getDigPattern(), facing,
                    flower -> flowerService.collectFlower(simulatorPlayer, flower));
        }, tool.getCooldown().toMillis(), TimeUnit.MILLISECONDS);
    }

    /**
     * @return the cardinal direction nearest to the yaw
     */
    private static BlockFace getFacing(float yaw) {
        // Minecraft yaw: 0 = south, 90 = west, 180 = north, 270 = east
        return switch (Math.floorMod(Math.round(yaw / 90f), 4)) {
            case 1 -> BlockFace.WEST;
            case 2 -> BlockFace.NORTH;
            case 3 -> BlockFace.EAST;
            default -> BlockFace.SOUTH;
        };
    }

}
