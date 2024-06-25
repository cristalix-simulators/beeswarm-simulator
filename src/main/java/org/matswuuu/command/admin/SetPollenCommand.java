package org.matswuuu.command.admin;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.matswuuu.user.User;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.setpollen")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SetPollenCommand implements CommandListener {

    CommandData command;

    @CommandHandler
    public boolean execute(User target, long amount) {
        target.setPollen(amount);
        return true;
    }

}
