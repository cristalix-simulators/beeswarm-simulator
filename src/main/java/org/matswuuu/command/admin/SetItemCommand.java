package org.matswuuu.command.admin;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.setitem")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class SetItemCommand implements CommandListener {

    UserRepository userRepository;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(User target, AbstractItem item, int amount) {
        userRepository.changeItemAmount(target, item, amount);
        return true;
    }

}
