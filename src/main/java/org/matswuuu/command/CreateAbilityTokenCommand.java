package org.matswuuu.command;

import com.google.gson.Gson;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.abilities.AbilityManager;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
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
    boolean execute(User user, String s, String[] args) {
        val bee = user.getBees().get(Integer.parseInt(args[2]));
        if (bee == null)
            throw new IllegalArgumentException("Bee is null");
        val ability = bee.getAbilities().get(args[1]);
        if (ability == null)
            throw new IllegalArgumentException("Ability not found");

        abilityManager.createToken(bee, user, ability);

        return true;
    }

}
