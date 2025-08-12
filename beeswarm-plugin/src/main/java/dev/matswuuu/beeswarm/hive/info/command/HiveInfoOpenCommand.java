package dev.matswuuu.beeswarm.hive.info.command;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.hive.info.HiveInfoMenu;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Command(
        aliases = "hive",
        description = I18N.BEESWARM_VIP_COMMAND_HIVE_DESCRIPTION
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveInfoOpenCommand {

    HiveInfoMenu hiveInfoMenu;

    @CommandHandler
    public void execute(@Sender User gamePlayer) {
        if (!gamePlayer.isVip()) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_VIP_COMMAND_ONLY_VIP);
            return;
        }

        hiveInfoMenu.open(gamePlayer);
    }

}
