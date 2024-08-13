package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee.SpikeSpawnerTask;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Command(
        aliases = "mob"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class MobCommand {

    SchedulerService schedulerService;
    FieldService fieldService;

    @CommandHandler
    public void c(@Sender Player player) {
        var field = fieldService.getField("dandelion");
        schedulerService.runTaskTimer(new SpikeSpawnerTask(25, field), 0, 20);

//        player.getWorld().spawn(player.getLocation(), Zombie.class, zombie -> {
//            ModTransferManager.get().send("bss:mob-test", player, zombie.getEntityId());
//        });
    }

}
