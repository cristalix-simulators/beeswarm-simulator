package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.item.base.egg.EggService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.command.annotation.CommandEmptyValue;
import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.annotation.CommandRequiredRange;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.command.CommandSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@ConfigurationProperties("command.other.createbee")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CreateBeeCommand implements CommandListener {

    EggService eggService;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(CommandSender sender,
                           User target,
                           String beeType,
                           @CommandEmptyValue @CommandRequiredRange(min = 0) long bond
    ) {
        if (target == null) {
            sender.sendMessage(new TranslatableComponent("beeswarm.command.playeroffline"));
            return true;
        }

        var index = (int) target.getBees().stream()
                .filter(Objects::nonNull)
                .count();

        eggService.hatch(beeType, target, index, bond);
        return true;
    }

}
