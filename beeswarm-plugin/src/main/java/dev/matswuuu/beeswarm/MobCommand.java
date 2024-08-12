package dev.matswuuu.beeswarm;

import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.springframework.stereotype.Component;

@Command(
        aliases = "mob"
)
@Component
public class MobCommand {

    @CommandHandler
    public void c(@Sender Player player) {
        player.getWorld().spawn(player.getLocation(), Zombie.class, zombie -> {
            ModTransferManager.get().send("bss:mob-test", player, zombie.getEntityId());
        });
    }

}
