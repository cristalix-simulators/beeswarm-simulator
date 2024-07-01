package org.matswuuu.command.admin;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.command.CommandSender;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.setitem")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class SetItemCommand implements CommandListener {

    UserRepository userRepository;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(CommandSender sender, User target, AbstractItem item, int amount) {
        if (target == null) sender.sendMessage(new TranslatableComponent("beeswarm.command.playeroffline"));
        else userRepository.changeItemAmount(target, item, amount);

        return true;
    }

}
