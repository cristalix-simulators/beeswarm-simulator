package dev.matswuuu.simulator.beeswarm.equipment.tool.listener;

import dev.matswuuu.simulator.beeswarm.equipment.tool.ToolService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import net.minecraft.server.v1_12_R1.PacketPlayInArmAnimation;
import org.bukkit.entity.Player;
import ru.cristalix.core.tinyprotocol.ProtocolInjector;

public class ToolListener {

    public ToolListener(ToolService toolService) {
        ProtocolInjector.getInstance().register(PacketPlayInArmAnimation.class, event -> {
            Player player = event.getPlayer();
            MinecraftServer.SERVER.postToMainThread(() -> toolService.dig(player.getBungeePlayer()));
        }, 0);
    }

}
