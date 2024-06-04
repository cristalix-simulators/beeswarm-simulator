package org.matswuuu.command.screen;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.bear.quest.QuestManager;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.guide.glossary.bee.BeeGlossaryManager;
import org.matswuuu.user.User;

import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OpenBeeGlossaryScreenCommand extends AbstractCommand {

    BeeGlossaryManager beeGlossaryManager;

    @Inject
    public OpenBeeGlossaryScreenCommand(CommandHandler handler, BeeGlossaryManager beeGlossaryManager) {
        super("beeglossary", 3, TimeUnit.SECONDS, handler);
        this.beeGlossaryManager = beeGlossaryManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        beeGlossaryManager.loadGlossary(player);

        return false;
    }

}
