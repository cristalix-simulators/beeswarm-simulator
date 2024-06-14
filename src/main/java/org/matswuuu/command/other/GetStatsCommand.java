package org.matswuuu.command.other;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.matswuuu.command.AbstractUserCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.command.CommandPermission;
import org.matswuuu.hive.bee.ability.AbilityManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.core.i18n.I18n;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class GetStatsCommand extends AbstractUserCommand {

    @Inject
    public GetStatsCommand(CommandHandler handler) {
        super("stats", 15, TimeUnit.SECONDS, handler);
    }

    @Override
    public boolean execute(CommandSender sender, User target, String[] args) {
        val builder = new StringBuilder();
        for (val e : target.getStats().entrySet())
            builder.append(I18n.of(e.getKey().getName(), e.getValue() * 100)).append("\n");

        new AdvancedModTransfer()
                .writeString(builder.toString())
                .send("bss:stats", target);

        return true;
    }

}
