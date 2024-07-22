package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.command.CommandSender;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.setpollen")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SetPollenCommand implements CommandListener {

    CommandData command;

    @CommandHandler
    public boolean execute(CommandSender sender, User target, long amount) {
        if (target == null) sender.sendMessage(new TranslatableComponent("beeswarm.command.playeroffline"));
        else target.setPollen(amount);

        return true;
    }

}
