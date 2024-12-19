package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;


@Command(
        aliases = "stats",
        description = "beeswarm.command.StatName.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GetStatsCommand {

    StatService statService;

    @Cooldown(value = 5, id = "StatName")
    @CommandHandler
    public void execute(@Sender User sender,
                        @DefaultValue Player target) {
        var userTarget = target == null ? sender : UserUtil.getUser(target);
        ModTransferManager.get().send(ModTransferChannel.STATS_SCREEN_OPEN, sender,
                statService.getCharacteristics(userTarget.getStatMap(), true));
    }

}