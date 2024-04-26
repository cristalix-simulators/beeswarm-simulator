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
import org.matswuuu.hive.bee.abilities.AbilityManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

import java.util.concurrent.TimeUnit;

@Manager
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
        if (bee == null)
            throw new IllegalArgumentException("Bee is null");
        System.out.println(bee.getAbilities());
        val ability = bee.getAbilities().get(args[1]);
        if (ability == null)
            throw new IllegalArgumentException("Ability not found");

        abilityManager.createToken(bee, target, ability);

        return true;
    }
}
