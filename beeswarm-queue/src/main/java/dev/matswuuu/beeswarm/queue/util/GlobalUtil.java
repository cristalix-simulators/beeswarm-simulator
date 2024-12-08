package dev.matswuuu.beeswarm.queue.util;

import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.GameMode;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.display.messages.MovementInput;

import java.util.UUID;

@UtilityClass
public class GlobalUtil {

    public void activateBlockMove(Player player, EntityArmorStand armorStand) {
        var uuid = player.getUniqueId();

        player.setGameMode(GameMode.SPECTATOR);
        player.setAllowFlight(true);
        player.setFlying(true);

        var entityPlayer = PlayerUtil.getEntity(player);

        var info = new PacketPlayOutPlayerInfo();
        info.a = PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_GAME_MODE;
        info.b.add(new PacketPlayOutPlayerInfo.PlayerInfoData(
                entityPlayer.getProfile(),
                entityPlayer.ping,
                EnumGamemode.ADVENTURE,
                entityPlayer.listName)
        );

        PlayerUtil.sendPacket(player, info);
        PlayerUtil.sendPacket(player, new PacketPlayOutGameStateChange(3, 3F));

        IDisplayService.get().sendMovementInput(uuid, MovementInput.builder()
                .allowBackwards(false)
                .allowForward(false)
                .allowJumps(false)
                .allowShift(false)
                .allowLeft(false)
                .allowRight(false)
                .allowSprint(false)
                .build()
        );

        PlayerUtil.sendPacket(player, new PacketPlayOutCamera(armorStand));
    }

}