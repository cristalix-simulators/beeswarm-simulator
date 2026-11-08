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
            int quarterTurns = getQuarterTurns(player.getLocation().getYaw());

            for (double[] offset : tool.getDigPattern().getBlockOffsets()) {
                double[] rotated = rotate(offset, quarterTurns);
                int offsetX = (int) rotated[0];
                int offsetZ = (int) rotated[1];
                Block relative = standingBlock.getRelative(offsetX, 0, offsetZ);
                fieldService.getFieldFlower(relative)
                        .ifPresent(flower -> flowerService.collectFlower(simulatorPlayer, flower));
            }
        }, tool.getCooldown().toMillis(), TimeUnit.MILLISECONDS);
    }

    /**
     * Clockwise quarter turns from north, snapped to the nearest cardinal direction.
     * The unrotated pattern faces north, i.e. its top row is in front of the player.
     */
    private static int getQuarterTurns(float yaw) {
        // Minecraft yaw: 0 = south, 90 = west, 180 = north, 270 = east
        return Math.floorMod(Math.round(yaw / 90f) + 2, 4);
    }

    private static double[] rotate(double[] offset, int quarterTurns) {
        double x = offset[0];
        double z = offset[1];
        return switch (quarterTurns) {
            case 1 -> new double[]{-z, x};
            case 2 -> new double[]{-x, -z};
            case 3 -> new double[]{z, -x};
            default -> new double[]{x, z};
        };
    }

}
