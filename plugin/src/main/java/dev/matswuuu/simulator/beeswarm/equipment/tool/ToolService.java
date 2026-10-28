package dev.matswuuu.simulator.beeswarm.equipment.tool;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.pollen.PollenService;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

public class ToolService {

    private final FieldService fieldService;
    private final PollenService pollenService;

    public ToolService(FieldService fieldService, PollenService pollenService) {
        this.fieldService = fieldService;
        this.pollenService = pollenService;
    }

    public void dig(BeeSwarmPlayer simulatorPlayer) {
        Tool tool = simulatorPlayer.getEquipment(EquipmentType.TOOL);
        Player player = simulatorPlayer.getPlayer();
        Block standingBlock = player.getLocation().getBlock().getRelative(BlockFace.DOWN);
        int quarterTurns = getQuarterTurns(player.getLocation().getYaw());

        for (double[] offset : tool.getDigPattern().getBlockOffsets()) {
            double[] rotated = rotate(offset, quarterTurns);
            int offsetX = (int) rotated[0];
            int offsetZ = (int) rotated[1];
            Block relative = standingBlock.getRelative(offsetX, 0, offsetZ);
            fieldService.getFlower(relative)
                    .ifPresent(flower -> pollenService.addPollen(simulatorPlayer, flower));
        }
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
