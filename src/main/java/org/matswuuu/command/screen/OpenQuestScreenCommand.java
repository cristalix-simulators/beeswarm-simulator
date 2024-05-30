package org.matswuuu.command.screen;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.bear.quest.QuestManager;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.user.User;

import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OpenQuestScreenCommand extends AbstractCommand {

    QuestManager questManager;

    @Inject
    public OpenQuestScreenCommand(CommandHandler handler, QuestManager questManager) {
        super("quests", 3, TimeUnit.SECONDS, handler);
        this.usageMessage += "<loaded>";
        this.questManager = questManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        User user = player.getBungeePlayer();
        questManager.sendQuests(user);

        return false;
    }

}
