package org.matswuuu.command.other;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.guide.GuideManager;

import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class GuideStartCommand extends AbstractCommand {

    GuideManager guideManager;

    @Inject
    public GuideStartCommand(CommandHandler handler, GuideManager guideManager) {
        super("guidestart", 5, TimeUnit.SECONDS, handler);
        this.guideManager = guideManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        guideManager.start(player, 0);

        return false;
    }

}
