package dev.matswuuu.beeswarm.entity.command;

import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Range;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = EntityCommand.class,
        value = @Command(
                aliases = "reward",
                permissions = "beeswarm.admin"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityViewRewardCommand {

    RewardService rewardService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) User target,
                        String mobId) {
        target.getMobs().stream()
                .filter(mob -> mob.getOriginalName().equalsIgnoreCase(mobId))
                .findFirst()
                .ifPresentOrElse(mob -> rewardService.openPossibleRewardMenu(target, mob.getReward()),
                        () -> sender.sendMessage("no such mob"));
    }

}
