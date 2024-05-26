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
import org.matswuuu.hive.bee.ability.AbilityManager;
import org.matswuuu.user.User;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CreateAbilityTokenCommand extends AbstractUserCommand {

    AbilityManager abilityManager;

    @Inject
    public CreateAbilityTokenCommand(CommandHandler handler, AbilityManager abilityManager) {
        super("createabilitytoken", 1, TimeUnit.SECONDS, handler, CommandPermission.ADMIN);
        this.usageMessage += "<ability> <bee index>";
        this.abilityManager = abilityManager;
    }

    @Override
    public boolean execute(CommandSender sender, User target, String[] args) {
        val bee = target.getBees().get(Integer.parseInt(args[2]));
        Objects.requireNonNull(bee, "Bee is null");
        val ability = bee.getAbilities().get(args[1]);
        Objects.requireNonNull(ability, "Ability is null");

        abilityManager.createToken(bee, target, ability, target.getPlayer().getLocation().subtract(0, 1, 0));

        return true;
    }

}
