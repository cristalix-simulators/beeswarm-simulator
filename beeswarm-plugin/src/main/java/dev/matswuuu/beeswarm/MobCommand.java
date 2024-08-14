package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.mob.AbstractMob;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.AreaMob;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee.SpikeSpawnerTask;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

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
    public void c(@Sender User user) {
        var mob = AreaMob.builder().build();
        mob.spawn(List.of(user), user.getPlayer().getLocation());
    }

}
