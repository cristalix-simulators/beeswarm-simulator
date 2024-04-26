package org.matswuuu.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

import java.util.concurrent.TimeUnit;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SetItemCommand extends AbstractUserCommand {

    ItemManager itemManager;

    @Inject
    public SetItemCommand(CommandHandler handler, ItemManager itemManager) {
        super("setitem", 1, TimeUnit.SECONDS, handler, CommandPermission.ADMIN);
        this.usageMessage += "<item> <amount>";
        this.itemManager = itemManager;
    }

    @Override
    boolean execute(User user, String s, String[] args) {
        val item = itemManager.getItem(args[1]);
        if (item == null) return false;

        val amount = Integer.parseInt(args[2]);
        user.setItem(item, amount);

        return true;
    }

}
