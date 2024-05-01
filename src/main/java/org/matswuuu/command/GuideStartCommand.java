package org.matswuuu.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.guide.GuideManager;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuideStartCommand extends AbstractCommand {

    GuideManager guideManager;

    @Inject
    public GuideStartCommand(CommandHandler handler, GuideManager guideManager) {
        super("guidestart", 5, TimeUnit.SECONDS, handler);
        this.guideManager = guideManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        guideManager.start(player);

        return false;
    }
}
