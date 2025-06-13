package dev.matswuuu.beeswarm.hive.info;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import org.springframework.stereotype.Component;

@Command(
        aliases = "hive",
        description = I18N.BEESWARM_VIP_COMMAND_HIVE_DESCRIPTION
)
@Component
public class HiveInfoOpenCommand {

    public void open(User gamePlayer) {
        var discoveredBees = gamePlayer.getBees().getDiscoveredBeesMap().keySet();
        ModTransferManager.get().send(MessageChannel.HIVE_INFO_SCREEN_OPEN, gamePlayer, discoveredBees);
    }

    @CommandHandler
    public void execute(@Sender User gamePlayer) {
        if (!gamePlayer.isVip()) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_VIP_COMMAND_ONLY_VIP);
            return;
        }

        open(gamePlayer);
    }

}
