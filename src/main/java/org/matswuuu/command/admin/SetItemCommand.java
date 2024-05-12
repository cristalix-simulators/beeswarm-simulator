package org.matswuuu.command.admin;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.matswuuu.command.AbstractUserCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.command.CommandPermission;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;

import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SetItemCommand extends AbstractUserCommand {

    UserRepository userRepository;
    ItemManager itemManager;

    @Inject
    public SetItemCommand(CommandHandler handler, UserRepository userRepository, ItemManager itemManager) {
        super("setitem", 1, TimeUnit.SECONDS, handler, CommandPermission.ADMIN);
        this.usageMessage += "<item> <amount>";
        this.userRepository = userRepository;
        this.itemManager = itemManager;
    }

    @Override
    public boolean execute(CommandSender sender, User target, String[] args) {
        val item = itemManager.getItem(args[1]);
        if (item == null) return false;

        val amount = Integer.parseInt(args[2]);
        userRepository.changeItemAmount(target, item, amount);

        return true;
    }

}
